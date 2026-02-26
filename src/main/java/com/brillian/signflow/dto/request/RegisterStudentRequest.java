package com.brillian.signflow.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterStudentRequest {
    
    @NotBlank(message = "Nomor Induk mahasiswa is required")
    @Size(max = 50, message = "Nomor Induk must not eceed 50 characters")
    private String nomorInduk;
    
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(min = 15, message = "Email must not eceed 50 characters")
    private String email;
    
    @NotBlank(message = "Student name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotNull(message = "Study program ID is required")
    private UUID studyProgramId;

    @NotNull(message = "Batch year is required")
    @Min(value = 1900, message = "Batch year must be valid")
    @Max(value = 2100, message = "Batch year must be valid")
    private Integer batchYear;

    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String phone;

    @Size(max = 500, message = "Address must not exceed 500 characters")
    private String address;


}
