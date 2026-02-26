package com.brillian.signflow.service;

import com.brillian.signflow.dto.request.GenerateKpiRequest;
import com.brillian.signflow.dto.response.KpiLecturerResponse;
import com.brillian.signflow.dto.response.view.KpiSummaryResponse;
import com.brillian.signflow.exception.AlreadyExistsException;
import com.brillian.signflow.exception.BadRequestException;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.model.entities.KpiLecturer;
import com.brillian.signflow.model.entities.Lecturer;
import com.brillian.signflow.model.enums.LogAction;
import com.brillian.signflow.repo.KpiLecturerRepository;
import com.brillian.signflow.repo.LecturerRepository;
import com.brillian.signflow.repo.RequestLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class KpiLecturerService {

    private final KpiLecturerRepository kpiRepository;
    private final LecturerRepository lecturerRepository;
    private final RequestLogRepository requestLogRepository;

    // ========================================
    // GENERATE KPI
    // ========================================

    /**
     * Generate KPI for specific lecturer and period
     */
    @Transactional
    public KpiLecturerResponse generateKpiForLecturer(GenerateKpiRequest request) {
        log.info("Generating KPI for lecturer: {}, period: {} to {}", 
                 request.getLecturerId(), request.getPeriodStart(), request.getPeriodEnd());

        // Validate period
        validatePeriod(request.getPeriodStart(), request.getPeriodEnd());

        // Get lecturer
        Lecturer lecturer = lecturerRepository.findById(request.getLecturerId())
                .orElseThrow(() -> new ResourceNotFoundException("Lecturer", "id", request.getLecturerId()));

        // Check if KPI already exists
        if (kpiRepository.existsByLecturerIdAndPeriodStartAndPeriodEnd(
                request.getLecturerId(), request.getPeriodStart(), request.getPeriodEnd())) {
            throw new AlreadyExistsException(
                "KPI already exists for this lecturer and period. Use update instead.");
        }

        // Calculate statistics
        KpiStats stats = calculateKpiStats(request.getLecturerId(), 
                                          request.getPeriodStart(), 
                                          request.getPeriodEnd());

        // Create KPI record
        KpiLecturer kpi = KpiLecturer.builder()
                .lecturer(lecturer)
                .periodStart(request.getPeriodStart())
                .periodEnd(request.getPeriodEnd())
                .totalRequests(stats.totalRequests)
                .totalApproved(stats.totalApproved)
                .totalRejected(stats.totalRejected)
                .totalExpired(stats.totalExpired)
                .totalEscalated(stats.totalEscalated)
                .avgResponseTimeMinutes(stats.avgResponseTime)
                .build();

        KpiLecturer saved = kpiRepository.save(kpi);

        log.info("KPI generated successfully for lecturer {}", request.getLecturerId());

        return mapToKpiResponse(saved);
    }

    /**
     * Generate KPI for all active lecturers
     */
    @Transactional
    public List<KpiLecturerResponse> generateKpiForAllLecturers(
            LocalDate periodStart, 
            LocalDate periodEnd) {
        
        log.info("Generating KPI for all lecturers, period: {} to {}", periodStart, periodEnd);

        validatePeriod(periodStart, periodEnd);

        List<Lecturer> lecturers = lecturerRepository.findAll().stream()
                .filter(l -> l.getIsActive())
                .collect(Collectors.toList());

        List<KpiLecturerResponse> results = new ArrayList<>();

        for (Lecturer lecturer : lecturers) {
            try {
                // Skip if already exists
                if (kpiRepository.existsByLecturerIdAndPeriodStartAndPeriodEnd(
                        lecturer.getId(), periodStart, periodEnd)) {
                    log.info("KPI already exists for lecturer {}, skipping", lecturer.getId());
                    continue;
                }

                // Calculate and save
                KpiStats stats = calculateKpiStats(lecturer.getId(), periodStart, periodEnd);

                KpiLecturer kpi = KpiLecturer.builder()
                        .lecturer(lecturer)
                        .periodStart(periodStart)
                        .periodEnd(periodEnd)
                        .totalRequests(stats.totalRequests)
                        .totalApproved(stats.totalApproved)
                        .totalRejected(stats.totalRejected)
                        .totalExpired(stats.totalExpired)
                        .totalEscalated(stats.totalEscalated)
                        .avgResponseTimeMinutes(stats.avgResponseTime)
                        .build();

                KpiLecturer saved = kpiRepository.save(kpi);
                results.add(mapToKpiResponse(saved));

            } catch (Exception e) {
                log.error("Failed to generate KPI for lecturer {}", lecturer.getId(), e);
            }
        }

        log.info("Generated KPI for {} lecturers", results.size());

        return results;
    }

    // ========================================
    // QUERY KPI
    // ========================================

    /**
     * Get KPI by lecturer ID
     */
    @Transactional(readOnly = true)
    public Page<KpiLecturerResponse> getKpiByLecturer(UUID lecturerId, Pageable pageable) {
        Page<KpiLecturer> kpis = kpiRepository.findByLecturerId(lecturerId, pageable);
        return kpis.map(this::mapToKpiResponse);
    }

    /**
     * Get KPI by period range
     */
    @Transactional(readOnly = true)
    public List<KpiLecturerResponse> getKpiByPeriod(LocalDate startDate, LocalDate endDate) {
        List<KpiLecturer> kpis = kpiRepository.findByPeriodRange(startDate, endDate);
        return kpis.stream()
                .map(this::mapToKpiResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get KPI summary using database view
     */
    @Transactional(readOnly = true)
    public List<KpiSummaryResponse> getKpiSummary(UUID lecturerId) {
        List<Object[]> results = kpiRepository.getKpiSummary(lecturerId);
        
        return results.stream()
                .map(this::mapToKpiSummary)
                .collect(Collectors.toList());
    }

    /**
     * Get latest KPI for all lecturers
     */
    @Transactional(readOnly = true)
    public List<KpiLecturerResponse> getLatestKpiForAllLecturers() {
        List<KpiLecturer> kpis = kpiRepository.findLatestKpiForAllLecturers();
        return kpis.stream()
                .map(this::mapToKpiResponse)
                .collect(Collectors.toList());
    }

    // ========================================
    // HELPER METHODS
    // ========================================

    /**
     * Calculate KPI statistics from request_logs
     */
    private KpiStats calculateKpiStats(UUID lecturerId, LocalDate periodStart, LocalDate periodEnd) {
        KpiStats stats = new KpiStats();

        // Count by action type
        stats.totalApproved = requestLogRepository.countByLecturerAndActionAndPeriod(
            lecturerId, LogAction.APPROVED, periodStart.atStartOfDay(), periodEnd.plusDays(1).atStartOfDay()
        );

        stats.totalRejected = requestLogRepository.countByLecturerAndActionAndPeriod(
            lecturerId, LogAction.REJECTED, periodStart.atStartOfDay(), periodEnd.plusDays(1).atStartOfDay()
        );

        stats.totalExpired = requestLogRepository.countByLecturerAndActionAndPeriod(
            lecturerId, LogAction.EXPIRED, periodStart.atStartOfDay(), periodEnd.plusDays(1).atStartOfDay()
        );

        stats.totalEscalated = requestLogRepository.countByLecturerAndActionAndPeriod(
            lecturerId, LogAction.ESCALATED, periodStart.atStartOfDay(), periodEnd.plusDays(1).atStartOfDay()
        );

        stats.totalRequests = stats.totalApproved + stats.totalRejected + 
                             stats.totalExpired + stats.totalEscalated;

        // Calculate average response time
        Double avgTime = requestLogRepository.getAvgResponseTimeByLecturerAndPeriod(
            lecturerId, periodStart.atStartOfDay(), periodEnd.plusDays(1).atStartOfDay()
        );

        stats.avgResponseTime = avgTime != null 
            ? BigDecimal.valueOf(avgTime).setScale(2, RoundingMode.HALF_UP) 
            : BigDecimal.ZERO;

        return stats;
    }

    private void validatePeriod(LocalDate periodStart, LocalDate periodEnd) {
        if (periodStart.isAfter(periodEnd)) {
            throw new BadRequestException("Period start must be before period end");
        }

        if (periodEnd.isAfter(LocalDate.now())) {
            throw new BadRequestException("Period end cannot be in the future");
        }
    }

    private KpiLecturerResponse mapToKpiResponse(KpiLecturer kpi) {
        BigDecimal approvalRate = BigDecimal.ZERO;
        if (kpi.getTotalRequests() > 0) {
            approvalRate = BigDecimal.valueOf(kpi.getTotalApproved())
                    .divide(BigDecimal.valueOf(kpi.getTotalRequests()), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal avgHours = kpi.getAvgResponseTimeMinutes() != null
                ? kpi.getAvgResponseTimeMinutes().divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return KpiLecturerResponse.builder()
                .id(kpi.getId())
                .lecturerId(kpi.getLecturer().getId())
                .lecturerName(kpi.getLecturer().getName())
                .lecturerNomorInduk(kpi.getLecturer().getUser().getNomorInduk())
                .periodStart(kpi.getPeriodStart())
                .periodEnd(kpi.getPeriodEnd())
                .totalRequests(kpi.getTotalRequests())
                .totalApproved(kpi.getTotalApproved())
                .totalRejected(kpi.getTotalRejected())
                .totalExpired(kpi.getTotalExpired())
                .totalEscalated(kpi.getTotalEscalated())
                .avgResponseTimeMinutes(kpi.getAvgResponseTimeMinutes())
                .avgResponseTimeHours(avgHours)
                .approvalRate(approvalRate)
                .createdAt(kpi.getCreatedAt())
                .updatedAt(kpi.getUpdatedAt())
                .build();
    }

    private KpiSummaryResponse mapToKpiSummary(Object[] row) {
        return KpiSummaryResponse.builder()
                .lecturerName((String) row[0])
                .lecturerNomorInduk((String) row[1])
                .positionName((String) row[2])
                .positionLevel((Integer) row[3])
                .isStructural((Boolean) row[4])
                .studyProgramName((String) row[5])
                .totalRequests((Long) row[6])
                .approved((Long) row[7])
                .rejected((Long) row[8])
                .expired((Long) row[9])
                .avgResponseMinutes((BigDecimal) row[10])
                .approvalRate((BigDecimal) row[11])
                .build();
    }

    // Inner class for statistics
    private static class KpiStats {
        Integer totalRequests = 0;
        Integer totalApproved = 0;
        Integer totalRejected = 0;
        Integer totalExpired = 0;
        Integer totalEscalated = 0;
        BigDecimal avgResponseTime = BigDecimal.ZERO;
    }
}