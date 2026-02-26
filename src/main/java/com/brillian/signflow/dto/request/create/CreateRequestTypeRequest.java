package com.brillian.signflow.dto.request.create;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateRequestTypeRequest {
    
    @NotBlank(message = "Code is required")
    @Size(min = 2, max = 20, message = "RequestTypeCode must be between 2 and 20 character")
    private String code;
    
    @NotBlank(message = "Name is required")
    @Size(min = 4, max = 100, message = "name must be between 2 and 20 character")
    private String name;
    
    private String description;

    @NotNull
    private UUID workflowTemplateId;

    private Boolean requiresDocument;
    
}
