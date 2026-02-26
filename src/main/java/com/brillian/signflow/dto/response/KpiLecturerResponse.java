package com.brillian.signflow.dto.response;

// ========================================
// RESPONSE DTOs
// ========================================

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KpiLecturerResponse {
    
    private UUID id;
    
    // Lecturer info
    private UUID lecturerId;
    private String lecturerName;
    private String lecturerNomorInduk;
    
    // Period
    private LocalDate periodStart;
    private LocalDate periodEnd;
    
    // Statistics
    private Integer totalRequests;
    private Integer totalApproved;
    private Integer totalRejected;
    private Integer totalExpired;
    private Integer totalEscalated;
    
    // Performance metrics
    private BigDecimal avgResponseTimeMinutes;
    private BigDecimal avgResponseTimeHours;
    private BigDecimal approvalRate; // percentage
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}



