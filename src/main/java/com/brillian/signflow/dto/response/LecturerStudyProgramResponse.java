package com.brillian.signflow.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LecturerStudyProgramResponse {

    private UUID id;

    // Lecturer
    private UUID lecturerId;
    private String lecturerName;


    // Study Program
    private UUID studyProgramId;
    private String studyProgramName;
    private String studyProgramCode;

    // Position
    private Boolean isStructural;
    private Integer positionLevel;
    private String positionName;

    // Status & Dates
    private Boolean isActive;
    private LocalDate startDate;
    private LocalDate endDate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

