package com.brillian.signflow.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserProfileResponse {
    
    private String name;
    private String userType; // STUDENT or LECTURER
    
    // Student specific fields
    private String studyProgramName;
    private String studyProgramCode;
    private String facultyName;
    private Integer batchYear;
    
    // Lecturer specific fields (if needed)
    private String phone;
    private String address;
}
