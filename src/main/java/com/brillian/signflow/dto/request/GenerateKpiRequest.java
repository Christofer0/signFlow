package com.brillian.signflow.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

// ========================================
// REQUEST DTO
// ========================================

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateKpiRequest {

    private UUID lecturerId; // null = generate for all lecturers

    @NotNull(message = "Period start is required")
    private LocalDate periodStart;

    @NotNull(message = "Period end is required")
    private LocalDate periodEnd;
}

