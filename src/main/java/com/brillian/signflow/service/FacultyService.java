package com.brillian.signflow.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brillian.signflow.dto.request.FacultyRequest;
import com.brillian.signflow.dto.response.FacultyResponse;
import com.brillian.signflow.exception.AlreadyExistsException;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.mapper.FacultyMapper;
import com.brillian.signflow.mapper.StudyProgramMapper;
import com.brillian.signflow.model.entities.Faculty;
import com.brillian.signflow.model.entities.StudyProgram;
import com.brillian.signflow.repo.FacultyRepository;
import com.brillian.signflow.repo.StudyProgramRepository;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class FacultyService {
    private final FacultyRepository facultyRepository;
    private final StudyProgramRepository studyProgramRepository;
    private final FacultyMapper facultyMapper;
    private final StudyProgramMapper studyProgramMapper;

    @Transactional
    public FacultyResponse createFaculty(FacultyRequest request){
        log.info("Registering new Faculty with code: {}", request.getCode());

        if(facultyRepository.existsByCode(request.getCode())){
            throw new AlreadyExistsException("Faculty", "code",request.getCode());
        }

        Faculty faculty = Faculty.builder()
                    .name(request.getName())
                    .code(request.getCode())
                    .isActive(true)
                    .build();

        facultyRepository.save(faculty);

        log.info("Faculty registeres succesfully {}",request.getName());
    
        return FacultyResponse.builder()
            .name(request.getName())
            .code(request.getCode())
            .build();
    }

    @Transactional(readOnly = true)
    public Page<FacultyResponse> getAllFaculties(@NonNull Pageable pageable){
        return facultyRepository.findAll(pageable)
            .map(facultyMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public FacultyResponse getFacultyById(UUID facultyId){
        Faculty faculty = facultyRepository.findById(facultyId)
        .orElseThrow(() -> new ResourceNotFoundException("faculty", "facultyId", facultyId));

        return facultyMapper.toResponse(faculty);
    }

    @Transactional
    public FacultyResponse updateFaculty(@NonNull UUID facultyId,@NonNull FacultyRequest request){
        log.info("Updating profile for faculty {}", facultyId);
   
        Faculty faculty = facultyRepository.findById(facultyId)
            .orElseThrow(() -> new ResourceNotFoundException("faculty", "facultyId", facultyId));

        if(request.getCode() != null){
            faculty.setCode(request.getCode());;
        }
        if(request.getName() != null){
            faculty.setName(request.getName());
        }

        Faculty updateFaculty = facultyRepository.save(faculty);

        log.info("update Faculty Id {}",facultyId);

        return facultyMapper.toResponse(updateFaculty);
    }


    @Transactional
    public FacultyResponse softDeleteFaculty(UUID facultyId){
        log.info("SOFT DELETE for faculty {}", facultyId);

        Faculty faculty = facultyRepository.findById(facultyId)
            .orElseThrow(() -> new ResourceNotFoundException("Faculty", "id", facultyId.toString()));

        faculty.setIsActive(false);
        facultyRepository.save(faculty);

        return facultyMapper.toResponse(faculty);
    }

    @Transactional(readOnly = true)
    public FacultyResponse getStudyProgramByFaculty(UUID facultyId){
        log.info("GET Study Programs by faculty {}", facultyId);

        Faculty faculty = facultyRepository.findById(facultyId)
            .orElseThrow(() -> new ResourceNotFoundException("Faculty", "id", facultyId.toString()));

        List<StudyProgram> programs =
            studyProgramRepository.findByFacultyIdAndIsActiveTrue(facultyId);

        return FacultyResponse.builder()
                .id(faculty.getId())
                .code(faculty.getCode())
                .name(faculty.getName())
                .createdAt(faculty.getCreatedAt())
                .studyPrograms(
                    programs.stream()
                        .map(studyProgramMapper::toResponse)
                        .toList()
                )
                .build();
    }

}
