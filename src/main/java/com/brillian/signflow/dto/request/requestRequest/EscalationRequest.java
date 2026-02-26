package com.brillian.signflow.dto.request.requestRequest;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EscalationRequest {
    @NotBlank(message = "Reason is required")
    private String reason;

    private Boolean force = false;

    private String newLecturerId;

}
