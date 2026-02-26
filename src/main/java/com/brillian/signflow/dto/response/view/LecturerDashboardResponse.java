package com.brillian.signflow.dto.response.view;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LecturerDashboardResponse {

    private UUID lecturerId;
    private String lecturerName;
    private String lecturerNomorInduk;

    private Long pendingCount;
    private Long approvedCount;
    private Long rejectedCount;
    private Long expiredCount;

    private Long urgentCount;

    private BigDecimal avgResponseTimeMinutes;

}

