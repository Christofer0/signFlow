package com.brillian.signflow.dto.request.create;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateWorkflowAssignmentRequest {
    @NotNull
    @Min(1)
    @Max(3)
    private Integer level;

    @NotNull
    private UUID studyProgramId;

    @NotNull
    private UUID lecturerId;
}
