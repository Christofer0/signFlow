package com.brillian.signflow.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowAssignmentResponse {

    private UUID id;

    private Integer level;

    private Boolean isActive;

    private WorkflowTemplateSummary workflowTemplate;

    private StudyProgramSummary studyProgram;

    private LecturerSummary lecturer;

    private LocalDateTime createdAt;
}
