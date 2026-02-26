package com.brillian.signflow.dto.request.update;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateLecturerProfileRequest {

    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String phone;
}
