package com.brillian.signflow.repo;

import com.brillian.signflow.model.entities.KpiLecturer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface KpiLecturerRepository extends JpaRepository<KpiLecturer, UUID> {

    // Check if KPI already exists for this period
    boolean existsByLecturerIdAndPeriodStartAndPeriodEnd(
        UUID lecturerId, 
        LocalDate periodStart, 
        LocalDate periodEnd
    );

    // Find existing KPI
    Optional<KpiLecturer> findByLecturerIdAndPeriodStartAndPeriodEnd(
        UUID lecturerId, 
        LocalDate periodStart, 
        LocalDate periodEnd
    );

    // Find all KPIs for a lecturer
    @Query("SELECT k FROM KpiLecturer k " +
           "LEFT JOIN FETCH k.lecturer l " +
           "LEFT JOIN FETCH l.user " +
           "WHERE l.id = :lecturerId " +
           "ORDER BY k.periodStart DESC")
    Page<KpiLecturer> findByLecturerId(@Param("lecturerId") UUID lecturerId, Pageable pageable);

    // Find KPIs by period range
    @Query("SELECT k FROM KpiLecturer k " +
           "LEFT JOIN FETCH k.lecturer l " +
           "LEFT JOIN FETCH l.user " +
           "WHERE k.periodStart >= :startDate AND k.periodEnd <= :endDate " +
           "ORDER BY k.periodStart DESC")
    List<KpiLecturer> findByPeriodRange(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    // Find latest KPI for each lecturer
    @Query(value = """
        SELECT DISTINCT ON (k.lecturer_id) k.*
        FROM kpi_lecturer k
        ORDER BY k.lecturer_id, k.period_start DESC
        """, nativeQuery = true)
    List<KpiLecturer> findLatestKpiForAllLecturers();

    // Get KPI summary using database view
    @Query(value = """
        SELECT 
            lecturer_name,
            lecturer_nomor_induk,
            position_name,
            position_level,
            is_structural,
            study_program,
            total_requests,
            approved,
            rejected,
            expired,
            avg_response_minutes,
            approval_rate
        FROM vw_kpi_summary
        WHERE (:lecturerId IS NULL OR lecturer_id = :lecturerId)
        ORDER BY total_requests DESC
        """, nativeQuery = true)
    List<Object[]> getKpiSummary(@Param("lecturerId") UUID lecturerId);
}
