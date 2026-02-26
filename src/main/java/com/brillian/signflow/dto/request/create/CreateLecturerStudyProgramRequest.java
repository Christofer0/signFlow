package com.brillian.signflow.dto.request.create;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateLecturerStudyProgramRequest {

    @NotNull
    private UUID lecturerId;

    @NotNull
    private UUID studyProgramId;

    private Boolean isStructural = false;

    private Integer positionLevel;   // contoh: 3

    private String positionName;     // contoh: "Ketua Program Studi"

    private LocalDate startDate;     // optional, default = today
}
