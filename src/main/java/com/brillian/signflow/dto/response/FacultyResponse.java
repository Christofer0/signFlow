package com.brillian.signflow.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacultyResponse {
    
    private UUID id;
    private String name;
    private String code;
    private Boolean isActive;
    private LocalDateTime createdAt;

    
    private List<StudyProgramResponse> studyPrograms;
}
