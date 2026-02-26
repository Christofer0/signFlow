package com.brillian.signflow.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RequestTypeResponse {

    private UUID id;
    private String code;
    private String name;
    private String description;

    private Boolean requiresDocument;
    private Boolean isActive;

    private WorkflowTemplateSimpleResponse workflowTemplate;

    private LocalDateTime createdAt;
}

