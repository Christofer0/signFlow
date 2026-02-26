package com.brillian.signflow.controller;

import com.brillian.signflow.dto.request.GenerateKpiRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.KpiLecturerResponse;
import com.brillian.signflow.dto.response.view.KpiSummaryResponse;
import com.brillian.signflow.dto.response.PageResponse;
import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.service.KpiLecturerService;
import com.brillian.signflow.service.LecturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/kpi")
@RequiredArgsConstructor
public class KpiController {

    private final KpiLecturerService kpiService;
    private final LecturerService lecturerService;

    // ========================================
    // GENERATE KPI
    // ========================================

    /**
     * Generate KPI report for specific lecturer
     * POST /api/kpi/generate
     */
    @PostMapping("/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KpiLecturerResponse>> generateKpi(
            @Valid @RequestBody GenerateKpiRequest request) {
        
        log.info("POST /api/kpi/generate - Lecturer: {}, Period: {} to {}", 
                 request.getLecturerId(), request.getPeriodStart(), request.getPeriodEnd());

        KpiLecturerResponse response = kpiService.generateKpiForLecturer(request);

        return ResponseEntity.ok(ApiResponse.success("KPI generated successfully", response));
    }

    /**
     * Generate KPI for all lecturers
     * POST /api/kpi/generate-all
     */
    @PostMapping("/generate-all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<KpiLecturerResponse>>> generateKpiForAll(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd) {
        
        log.info("POST /api/kpi/generate-all - Period: {} to {}", periodStart, periodEnd);

        List<KpiLecturerResponse> responses = kpiService.generateKpiForAllLecturers(periodStart, periodEnd);
        if(responses == null){
                return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
            ApiResponse.success("KPI generated for " + responses.size() + " lecturers", responses)
        );
    }

    // ========================================
    // QUERY KPI
    // ========================================

    /**
     * Get KPI by lecturer ID (with pagination)
     * GET /api/kpi/lecturer/{lecturerId}?page=0&size=10
     */
    @GetMapping("/lecturer/{lecturerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public ResponseEntity<ApiResponse<PageResponse<KpiLecturerResponse>>> getKpiByLecturer(
            @PathVariable UUID lecturerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("GET /api/kpi/lecturer/{}", lecturerId);

        Pageable pageable = PageRequest.of(page, size, Sort.by("periodStart").descending());
        Page<KpiLecturerResponse> kpis = kpiService.getKpiByLecturer(lecturerId, pageable);

        return ResponseEntity.ok(
            ApiResponse.success("KPI retrieved", PageResponse.from(kpis))
        );
    }

    /**
     * Get my KPI (current lecturer)
     * GET /api/kpi/me
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<PageResponse<KpiLecturerResponse>>> getMyKpi(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("GET /api/kpi/me - User: {}", currentUser.getId());

        // Get lecturer from current user
        var lecturer = lecturerService.getLecturerByUserId(currentUser.getId());

        Pageable pageable = PageRequest.of(page, size, Sort.by("periodStart").descending());
        Page<KpiLecturerResponse> kpis = kpiService.getKpiByLecturer(lecturer.getId(), pageable);

        return ResponseEntity.ok(
            ApiResponse.success("Your KPI retrieved", PageResponse.from(kpis))
        );
    }

    /**
     * Get KPI by period range
     * GET /api/kpi/period?start=2025-01-01&end=2025-12-31
     */
    @GetMapping("/period")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<KpiLecturerResponse>>> getKpiByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        
        log.info("GET /api/kpi/period - Start: {}, End: {}", start, end);

        List<KpiLecturerResponse> kpis = kpiService.getKpiByPeriod(start, end);

        return ResponseEntity.ok(ApiResponse.success("KPI retrieved", kpis));
    }

    /**
     * Get KPI summary using database view
     * GET /api/kpi/summary?lecturerId=xxx (optional)
     */
    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<KpiSummaryResponse>>> getKpiSummary(
            @RequestParam(required = false) UUID lecturerId) {
        
        log.info("GET /api/kpi/summary - Lecturer: {}", lecturerId);

        List<KpiSummaryResponse> summary = kpiService.getKpiSummary(lecturerId);

        return ResponseEntity.ok(ApiResponse.success("KPI summary retrieved", summary));
    }

    /**
     * Get latest KPI for all lecturers
     * GET /api/kpi/latest
     */
    @GetMapping("/latest")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<KpiLecturerResponse>>> getLatestKpi() {
        
        log.info("GET /api/kpi/latest");

        List<KpiLecturerResponse> kpis = kpiService.getLatestKpiForAllLecturers();

        return ResponseEntity.ok(ApiResponse.success("Latest KPI retrieved", kpis));
    }
}