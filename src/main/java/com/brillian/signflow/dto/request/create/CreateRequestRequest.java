package com.brillian.signflow.dto.request.create;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateRequestRequest {
    @NotNull
    private UUID requestTypeId;
    
    private UUID documentId;
}
