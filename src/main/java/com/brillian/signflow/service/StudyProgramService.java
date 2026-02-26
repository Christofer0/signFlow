package com.brillian.signflow.service;

import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brillian.signflow.dto.request.StudyProgramRequest;
import com.brillian.signflow.dto.response.StudyProgramResponse;
import com.brillian.signflow.exception.AlreadyExistsException;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.model.entities.Faculty;
import com.brillian.signflow.model.entities.StudyProgram;
import com.brillian.signflow.repo.FacultyRepository;
import com.brillian.signflow.repo.StudyProgramRepository;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class StudyProgramService {
    private final StudyProgramRepository studyProgramRepository;
    private final FacultyRepository facultyRepository;

    @Transactional
    public StudyProgramResponse createStudyProgram(StudyProgramRequest request){
        log.info("Registering new Faculty with code: {}", request.getCode());

        if(studyProgramRepository.existsByCode(request.getCode())){
            throw new AlreadyExistsException("Study Program", "code", request.getCode());
        }

    UUID facultyId = Objects.requireNonNull(request.getFacultyId(), "facultyId must not be null");

    Faculty faculty = facultyRepository.findById(facultyId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Faculty",
            "id",
            facultyId.toString()
        ));


        StudyProgram studyProgram = 
                    StudyProgram.builder()
                .name(request.getName())
                .code(request.getCode())
                .faculty(faculty)
                .isActive(true)
                .build();

        studyProgramRepository.save(studyProgram);

        log.info("Faculty registeres succesfully {}", request.getName());

        return StudyProgramResponse.builder()
            .name(request.getName())
            .code(request.getCode())
            .build();

    } 

    @Transactional(readOnly = true)
    public Page<StudyProgramResponse> getAllStudyProgram(Pageable pageable){
        return studyProgramRepository.findAll(pageable)
            .map(this::mapToStudyProgramResponse);
    }

    @Transactional(readOnly = true)
    public StudyProgramResponse getStudyProgramById(UUID studyProgramId){
        StudyProgram studyProgram = studyProgramRepository.findById(studyProgramId)
            .orElseThrow(() -> new ResourceNotFoundException("Study Program", "stufyProgramId", studyProgramId));

        return mapToStudyProgramResponse(studyProgram);
    }

    @Transactional
    public StudyProgramResponse updateStudyProgram(UUID studyProgramId, StudyProgramRequest request){
        log.info("Updating profile for faculty {}", studyProgramId);

        StudyProgram studyProgram = studyProgramRepository.findById(studyProgramId)
            .orElseThrow(() -> new ResourceNotFoundException("Study Program","studyProgramId",studyProgramId));

        Faculty facultyId = facultyRepository.findById(request.getFacultyId())
            .orElseThrow(() -> new ResourceNotFoundException("Fakulty","facultyId", request.getFacultyId()));

        if(request.getCode() != null){
            studyProgram.setCode(request.getCode());
        }
        if(request.getName() != null){
            studyProgram.setName(request.getName());
        }
        if(facultyId != null){
            studyProgram.setFaculty(facultyId);
        }
        StudyProgram updateStudyProgram = studyProgramRepository.save(studyProgram);

        log.info("update Study Program Id {}",studyProgramId);

        return mapToStudyProgramResponse(updateStudyProgram);
    }

    @Transactional
    public StudyProgramResponse softDeleteFaculty(UUID studyProgramId){
        log.info("SOFT DELETE for faculty {}", studyProgramId);

        StudyProgram studyProgram = studyProgramRepository.findById(studyProgramId)
            .orElseThrow(() -> new ResourceNotFoundException("Faculty", "id", studyProgramId.toString()));

        studyProgram.setIsActive(false);
        studyProgramRepository.save(studyProgram);

        return mapToStudyProgramResponse(studyProgram);
    }

    @Transactional(readOnly = true)
    public Page<StudyProgramResponse>searchStudyProgram(String keyword, Pageable pageable){
        return studyProgramRepository.searchStudyPrograms(keyword, pageable)
            .map(this::mapToStudyProgramResponse);
    }

    private StudyProgramResponse mapToStudyProgramResponse (StudyProgram studyProgram){
        return StudyProgramResponse.builder()
            .id(studyProgram.getId())
            .code(studyProgram.getCode())
            .facultyId(studyProgram.getFaculty().getId())
            .name(studyProgram.getName())
            .isActive(studyProgram.getIsActive())
            .build();
    }

    
}
