package com.brillian.signflow.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudyProgramResponse {
    
    private UUID id;
    private String name;
    private String code;
    private UUID facultyId;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
