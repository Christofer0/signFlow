package com.brillian.signflow.dto.request.update;

import java.util.UUID;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateRequestTypeRequest {

    @Size(max = 100)
    private String name;

    private String description;

    private UUID workflowTemplateId;

    private Boolean requiresDocument;

    private Boolean isActive;
}

