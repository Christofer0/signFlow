package com.brillian.signflow.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.brillian.signflow.dto.request.create.CreateLecturerStudyProgramRequest;
import com.brillian.signflow.dto.request.update.UpdateLecturerStudyProgramRequest;
import com.brillian.signflow.dto.response.LecturerStudyProgramResponse;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.model.entities.Lecturer;
import com.brillian.signflow.model.entities.LecturerStudyProgram;
import com.brillian.signflow.model.entities.StudyProgram;
import com.brillian.signflow.repo.LecturerRepository;
import com.brillian.signflow.repo.LecturerStudyProgramRepository;
import com.brillian.signflow.repo.StudyProgramRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class LecturerStudyProgramService {
        
    private final LecturerStudyProgramRepository lecturerStudyProgramRepository;
    private final LecturerRepository lecturerRepository;
    private final StudyProgramRepository studyProgramRepository;


    @Transactional
    public LecturerStudyProgramResponse createLecturerStudyProgram(CreateLecturerStudyProgramRequest request){
        log.info("create new Lecturer Assignment : {}", request.getLecturerId());

        Lecturer lecturerExist = lecturerRepository.findById(request.getLecturerId())
            .orElseThrow(() -> new ResourceNotFoundException("Lecturer Id Not Found"));
            
        StudyProgram studyProgramExist = studyProgramRepository.findById(request.getStudyProgramId())
            .orElseThrow(() -> new ResourceNotFoundException("Study program not found"));

        LecturerStudyProgram assignmetn = 
                LecturerStudyProgram.builder()
                    .lecturer(lecturerExist)
                    .studyProgram(studyProgramExist)
                    .isStructural(request.getIsStructural())
                    .positionLevel(request.getPositionLevel())
                    .positionName(request.getPositionName())
                    .isActive(true)
                    .build();

        lecturerStudyProgramRepository.save(assignmetn);

        log.info("Lecturer Assignment created!!");

        return mapToLecturerStudyProgramResponse(assignmetn);

    }

    @Transactional(readOnly = true)
    public Page<LecturerStudyProgramResponse> getAllLecturerStudyProgram(Pageable pageable){
        Page<LecturerStudyProgram> lecturerStudyPrograms = lecturerStudyProgramRepository.findAll(pageable);
        return lecturerStudyPrograms.map(this::mapToLecturerStudyProgramResponse);
    }

    @Transactional(readOnly = true)
    public Page<LecturerStudyProgramResponse> getLecturersByStudyProgramId(UUID studyProgramId, Pageable pageable){

        Page<LecturerStudyProgram> lecturerPrograms =
                lecturerStudyProgramRepository.findActiveByStudyProgram(studyProgramId, pageable);

        return lecturerPrograms.map(this::mapToLecturerStudyProgramResponse);
    }

    @Transactional(readOnly = true)
    public Page<LecturerStudyProgramResponse> getLecturerProgramByLecturerId(UUID lecturerId, Pageable pageable){
        return lecturerStudyProgramRepository.findStudyProgramByLecturerId(lecturerId, pageable)
        .map(this::mapToLecturerStudyProgramResponse);
    }

    @Transactional
    public LecturerStudyProgramResponse updateAssignment(
        UUID lecturerProgramId, UpdateLecturerStudyProgramRequest request) {
            LecturerStudyProgram lecturerStudyProgram = lecturerStudyProgramRepository.findById(lecturerProgramId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecturer is not found"));

                if(request.getIsStructural() != null){
                    lecturerStudyProgram.setIsStructural(request.getIsStructural());
                }
                if(request.getPositionLevel() != null){
                    lecturerStudyProgram.setPositionLevel(request.getPositionLevel());
                }
                if(request.getPositionName() != null){
                    lecturerStudyProgram.setPositionName(request.getPositionName());
                }
                if(request.getEndDate() != null) {
                    lecturerStudyProgram.setEndDate(request.getEndDate());
                }

            LecturerStudyProgram updated = 
                lecturerStudyProgramRepository.save(lecturerStudyProgram);

            return mapToLecturerStudyProgramResponse(updated);
            
        }

    @Transactional
    public LecturerStudyProgramResponse softDelete(UUID lecturerProgramId){
        log.info("SOFT DELETE for lecturerAssignment {}", lecturerProgramId);

                LecturerStudyProgram lecturerStudyProgram = lecturerStudyProgramRepository.findById(lecturerProgramId)
                        .orElseThrow(() -> new ResourceNotFoundException("requestTypeById", "id", lecturerProgramId));

                lecturerStudyProgram.setIsActive(false);
                return mapToLecturerStudyProgramResponse(lecturerStudyProgram);
    }

    @Transactional(readOnly = true)
    public Page<LecturerStudyProgramResponse> getStructuralActive(Boolean isStructural, Pageable pageable){
        return lecturerStudyProgramRepository.findIsStructuralIsActive(isStructural, pageable)
        .map(this::mapToLecturerStudyProgramResponse);
    }

    private LecturerStudyProgramResponse mapToLecturerStudyProgramResponse(LecturerStudyProgram lsp){
    return LecturerStudyProgramResponse.builder()
            .id(lsp.getId())

            // Lecturer
            .lecturerId(lsp.getLecturer().getId())
            .lecturerName(lsp.getLecturer().getName())

            // Study Program
            .studyProgramId(lsp.getStudyProgram().getId())
            .studyProgramName(lsp.getStudyProgram().getName())
            .studyProgramCode(lsp.getStudyProgram().getCode())

            // Position
            .isStructural(lsp.getIsStructural())
            .positionLevel(lsp.getPositionLevel())
            .positionName(lsp.getPositionName())

            // Status
            .isActive(lsp.getIsActive())
            .startDate(lsp.getStartDate())
            .endDate(lsp.getEndDate())

            .createdAt(lsp.getCreatedAt())
            .updatedAt(lsp.getUpdatedAt())
            .build();
}



}
