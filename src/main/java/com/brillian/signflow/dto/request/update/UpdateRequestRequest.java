package com.brillian.signflow.dto.request.update;

import com.brillian.signflow.model.enums.RequestStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateRequestRequest {
    
    @NotNull
    private RequestStatus action;

    private String rejectionReason;
}
