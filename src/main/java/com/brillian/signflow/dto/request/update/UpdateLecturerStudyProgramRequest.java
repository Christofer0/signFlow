package com.brillian.signflow.dto.request.update;

import java.time.LocalDate;

import lombok.Data;

@Data
public class UpdateLecturerStudyProgramRequest {

    private Boolean isStructural;     // true / false

    private Integer positionLevel;    // contoh: 3

    private String positionName;      // contoh: "Ketua Program Studi"

    private Boolean isActive;         // true / false

    private LocalDate endDate;        // contoh: "2025-06-30"
}

