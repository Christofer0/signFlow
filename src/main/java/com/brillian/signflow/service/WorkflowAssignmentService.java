package com.brillian.signflow.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.dto.request.create.CreateWorkflowAssignmentRequest;
import com.brillian.signflow.dto.request.update.UpdateWorkflowAssignmentRequest;
import com.brillian.signflow.dto.response.LecturerSummary;
import com.brillian.signflow.dto.response.StudyProgramSummary;
import com.brillian.signflow.dto.response.WorkflowAssignmentResponse;
import com.brillian.signflow.dto.response.WorkflowTemplateSummary;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.model.entities.Lecturer;
import com.brillian.signflow.model.entities.StudyProgram;
import com.brillian.signflow.model.entities.WorkflowLevelAssignment;
import com.brillian.signflow.model.entities.WorkflowTemplate;
import com.brillian.signflow.repo.LecturerRepository;
import com.brillian.signflow.repo.StudyProgramRepository;
import com.brillian.signflow.repo.WorkflowAssignmentRepository;
import com.brillian.signflow.repo.WorkflowTemplateRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("null")
@Slf4j
@Service
@RestController
@RequiredArgsConstructor
public class WorkflowAssignmentService {
    private final WorkflowAssignmentRepository workflowAssignmentRepository;
    private final WorkflowTemplateRepository workflowTemplateRepository;
    private final StudyProgramRepository studyProgramRepository;
    private final LecturerRepository lecturerRepository;

    @Transactional
        public WorkflowAssignmentResponse createWorkflowAssignment(
                UUID workflowTemplateId,
                CreateWorkflowAssignmentRequest request) {

                log.info("create new Workflow Assignment with Workflow Template Id: {}", workflowTemplateId);

                WorkflowTemplate workflowTemplate = workflowTemplateRepository.findById(workflowTemplateId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "WorkflowTemplate", "id", workflowTemplateId));

                StudyProgram studyProgram = studyProgramRepository.findById(request.getStudyProgramId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "StudyProgram", "id", request.getStudyProgramId()));

                Lecturer lecturer = lecturerRepository.findById(request.getLecturerId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Lecturer", "id", request.getLecturerId()));

                WorkflowLevelAssignment assignment = WorkflowLevelAssignment.builder()
                        .workflowTemplate(workflowTemplate) 
                        .level(request.getLevel())
                        .studyProgram(studyProgram)
                        .lecturer(lecturer)
                        .isActive(true)
                        .build();

                WorkflowLevelAssignment saved = workflowAssignmentRepository.save(assignment);

                return mapToWorkflowAssignmentResponse(saved);
        }

        public List<WorkflowAssignmentResponse> getAllWorkflowAssignments(){
                List<WorkflowLevelAssignment> workflowLevelAssignments = workflowAssignmentRepository.findAll();
                
                return workflowLevelAssignments.stream()
                        .map(this::mapToWorkflowAssignmentResponse)
                        .toList();
        }

    @Transactional
        public WorkflowAssignmentResponse updateWorkflowAssignment(
                UUID workflowAssignmentId,
                UpdateWorkflowAssignmentRequest request) {

        WorkflowLevelAssignment assignment =
                workflowAssignmentRepository.findById(workflowAssignmentId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "WorkflowAssignment", "id", workflowAssignmentId));

        if (request.getLecturerId() != null) {

                Lecturer lecturer = lecturerRepository.findById(request.getLecturerId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Lecturer", "id", request.getLecturerId()));

                assignment.setLecturer(lecturer);
        }

        WorkflowLevelAssignment updated =
                workflowAssignmentRepository.save(assignment);

        log.info("Workflow Assignment updated: {}", updated.getId());

        return mapToWorkflowAssignmentResponse(updated);
        }

        @Transactional
        public WorkflowAssignmentResponse softDelete(UUID workflowAssignmentId) {
                
                log.info("SOFT DELETE for workflowAssignment {}", workflowAssignmentId);

                WorkflowLevelAssignment workflowLevelAssignment = workflowAssignmentRepository.findById(workflowAssignmentId)
                        .orElseThrow(() -> new ResourceNotFoundException("Workflowassignment", "id", workflowAssignmentId));

                workflowLevelAssignment.setIsActive(false);
                return mapToWorkflowAssignmentResponse(workflowLevelAssignment);
        }



        private WorkflowAssignmentResponse mapToWorkflowAssignmentResponse(
                WorkflowLevelAssignment assignment) {

                return WorkflowAssignmentResponse.builder()
                        .id(assignment.getId())
                        .level(assignment.getLevel())
                        .isActive(assignment.getIsActive())
                        .createdAt(assignment.getCreatedAt())
                        .workflowTemplate(
                                WorkflowTemplateSummary.builder()
                                .id(assignment.getWorkflowTemplate().getId())
                                .code(assignment.getWorkflowTemplate().getCode())
                                .name(assignment.getWorkflowTemplate().getName())
                                .build()
                        )
                        .studyProgram(
                                StudyProgramSummary.builder()
                                .id(assignment.getStudyProgram().getId())
                                .code(assignment.getStudyProgram().getCode())
                                .name(assignment.getStudyProgram().getName())
                                .build()
                        )
                        .lecturer(
                                LecturerSummary.builder()
                                .id(assignment.getLecturer().getId())
                                .name(assignment.getLecturer().getName())
                                .build()
                        )
                        .build();
                }


}
