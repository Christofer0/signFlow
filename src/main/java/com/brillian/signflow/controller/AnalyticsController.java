package com.brillian.signflow.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.analytics.AnalyticsApprovalRateResponse;
import com.brillian.signflow.dto.response.analytics.AnalyticsAvgProcessingTimeResponse;
import com.brillian.signflow.dto.response.analytics.AnalyticsDailyResponse;
import com.brillian.signflow.dto.response.analytics.AnalyticsMonthlyResponse;
import com.brillian.signflow.dto.response.analytics.AnalyticsTypeResponse;
import com.brillian.signflow.service.AnalyticsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    
    private final AnalyticsService analyticsService;


    /**
     * get analytics by lecturer
     * GET /api/analytics
     */
    @GetMapping("/requests/monthly")
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER')")
    public ResponseEntity<ApiResponse<AnalyticsMonthlyResponse>> getMonthlyRequests(
            @RequestParam Integer year) {

        AnalyticsMonthlyResponse response = analyticsService.getMonthlyRequests(year);

        return ResponseEntity.ok(
            ApiResponse.success("Monthly requests retrieved successfully", response)
        );
    }

    /**
     * Generate KPI report for specific lecturer
     * GET /api/analytics/by month
     */
    @GetMapping("/requests/daily")
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER')")
    public ResponseEntity<ApiResponse<AnalyticsDailyResponse>> getDailyRequests(
            @RequestParam Integer year,
            @RequestParam Integer month) {

        AnalyticsDailyResponse response = analyticsService.getDailyRequests(year, month);

        return ResponseEntity.ok(
            ApiResponse.success("Daily requests retrieved successfully", response)
        );
    }

    /**
     * Generate KPI report for specific lecturer
     * GET /api/analytics/by month
     */
    @GetMapping("/requests/by-type")
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER')")
    public ResponseEntity<ApiResponse<AnalyticsTypeResponse>> getRequestsByType() {

        AnalyticsTypeResponse response = analyticsService.getRequestsByType();

        return ResponseEntity.ok(
            ApiResponse.success("Requests by type retrieved successfully", response)
        );
    }

    @GetMapping("/approval-rate")
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER')")
    public ResponseEntity<ApiResponse<AnalyticsApprovalRateResponse>> getApprovalRate(
            @RequestParam Integer year) {

        AnalyticsApprovalRateResponse response = analyticsService.getApprovalRate(year);

        return ResponseEntity.ok(
            ApiResponse.success("Approval rate retrieved successfully", response)
        );
    }

    @GetMapping("/avg-processing-time")
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER')")
    public ResponseEntity<ApiResponse<AnalyticsAvgProcessingTimeResponse>> getAvgProcessingTime(
            @RequestParam Integer year) {

        AnalyticsAvgProcessingTimeResponse response = analyticsService.getAvgProcessingTime(year);

        return ResponseEntity.ok(
            ApiResponse.success("Average processing time retrieved successfully", response)
        );
    }


}


// GET    /api/analytics/requests/monthly     (Requests per month)
// GET    /api/analytics/requests/by-type     (Requests by type)
// GET    /api/analytics/approval-rate        (Approval rate trend)
// GET    /api/analytics/avg-processing-time  (Average processing time)