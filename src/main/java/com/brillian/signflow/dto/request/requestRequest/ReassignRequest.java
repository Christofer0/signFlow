package com.brillian.signflow.dto.request.requestRequest;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReassignRequest {
    
    @NotBlank(message = "lecturer is required")
    private String newLecturerId;
    
    @NotBlank(message = "Reason is required")    
    private String reason;
}


