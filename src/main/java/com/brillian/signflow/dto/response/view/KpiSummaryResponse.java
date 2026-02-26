package com.brillian.signflow.dto.response.view;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KpiSummaryResponse {

    private String lecturerName;
    private String lecturerNomorInduk;

    private String positionName;
    private Integer positionLevel;
    private Boolean isStructural;

    private String studyProgramName;

    private Long totalRequests;
    private Long approved;
    private Long rejected;
    private Long expired;

    private BigDecimal avgResponseMinutes;
    private BigDecimal approvalRate;
}

