package com.brillian.signflow.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponse {
    
    private UUID id;
    private String nomorInduk;
    private String name;
    private String email;
    private String studyProgramCode;
    private String studyProgramName;
    private String facultyName;
    private Integer batchYear;
    private String phone;
    private String address;
    private Boolean isActive;
    private LocalDateTime createdAt;
}