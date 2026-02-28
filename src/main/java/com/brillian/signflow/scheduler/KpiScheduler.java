package com.brillian.signflow.scheduler;

import com.brillian.signflow.service.KpiLecturerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class KpiScheduler {

    private final KpiLecturerService kpiService;

    /**
     * Auto-generate KPI every end of month
     * Runs at 01:00 AM on the 1st day of every month
     */
    @Scheduled(cron = "0 7 1 1 * *") // Every 1st day of month at 1 AM
    public void generateMonthlyKpi() {
        log.info("🗓️ Starting monthly KPI generation...");

        try {
            // Get previous month
            LocalDate today = LocalDate.now();
            LocalDate previousMonth = today.minusMonths(1);
            
            LocalDate periodStart = previousMonth.withDayOfMonth(1);
            LocalDate periodEnd = previousMonth.withDayOfMonth(previousMonth.lengthOfMonth());

            log.info("Generating KPI for period: {} to {}", periodStart, periodEnd);

            // Generate for all lecturers
            var results = kpiService.generateKpiForAllLecturers(periodStart, periodEnd);

            log.info("✅ Monthly KPI generation completed. Generated for {} lecturers", results.size());

        } catch (Exception e) {
            log.error("❌ Failed to generate monthly KPI", e);
        }
    }

    /**
     * Manual trigger for testing
     * Generate KPI for last month
     */
    public void generateLastMonthKpi() {
        LocalDate today = LocalDate.now();
        LocalDate previousMonth = today.minusMonths(1);
        
        LocalDate periodStart = previousMonth.withDayOfMonth(1);
        LocalDate periodEnd = previousMonth.withDayOfMonth(previousMonth.lengthOfMonth());

        log.info("Manual KPI generation for: {} to {}", periodStart, periodEnd);

        kpiService.generateKpiForAllLecturers(periodStart, periodEnd);
    }
}
