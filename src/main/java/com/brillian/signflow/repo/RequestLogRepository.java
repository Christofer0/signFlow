package com.brillian.signflow.repo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import com.brillian.signflow.model.entities.RequestLog;
import com.brillian.signflow.model.enums.LogAction;
import com.brillian.signflow.model.enums.RequestStatus;

@Repository
public interface RequestLogRepository extends JpaRepository<RequestLog, UUID> {
    

    @Query("SELECT rl FROM RequestLog rl " +
        "WHERE rl.request.id = :requestId")
    List<RequestLog> findByRequestId(@Param("requestId") UUID requestId);

    @Query("SELECT rl FROM RequestLog rl " +
        "WHERE rl.lecturer.id = :lecturerId " +
        "AND rl.action IN :actions " +  
        "ORDER BY rl.actionTime DESC") 
    Page<RequestLog> findByCurrentLecturerIdAndActionIn(
        @Param("lecturerId") UUID lecturerId,
        @Param("actions") List<RequestStatus> actions, 
        Pageable pageable
    );


    // Find logs by request ID
    List<RequestLog> findByRequestIdOrderByActionTimeAsc(UUID requestId);

    // Find logs by lecturer ID
    List<RequestLog> findByLecturerIdOrderByActionTimeDesc(UUID lecturerId);

    // ========================================
    // KPI CALCULATION QUERIES
    // ========================================

    /**
     * Count logs by lecturer, action, and period
     */
    @Query("SELECT COUNT(rl) FROM RequestLog rl " +
           "WHERE rl.lecturer.id = :lecturerId " +
           "AND rl.action = :action " +
           "AND rl.actionTime >= :periodStart " +
           "AND rl.actionTime < :periodEnd")
    Integer countByLecturerAndActionAndPeriod(
        @Param("lecturerId") UUID lecturerId,
        @Param("action") LogAction action,
        @Param("periodStart") LocalDateTime periodStart,
        @Param("periodEnd") LocalDateTime periodEnd
    );

    /**
     * Get average response time for lecturer in period
     */
    @Query("SELECT AVG(rl.responseDurationMinutes) FROM RequestLog rl " +
           "WHERE rl.lecturer.id = :lecturerId " +
           "AND rl.responseDurationMinutes IS NOT NULL " +
           "AND rl.actionTime >= :periodStart " +
           "AND rl.actionTime < :periodEnd")
    Double getAvgResponseTimeByLecturerAndPeriod(
        @Param("lecturerId") UUID lecturerId,
        @Param("periodStart") LocalDateTime periodStart,
        @Param("periodEnd") LocalDateTime periodEnd
    );

    /**
     * Get total requests handled by lecturer (distinct requests)
     */
    @Query("SELECT COUNT(DISTINCT rl.request.id) FROM RequestLog rl " +
           "WHERE rl.lecturer.id = :lecturerId " +
           "AND rl.actionTime >= :periodStart " +
           "AND rl.actionTime < :periodEnd")
    Long countDistinctRequestsByLecturerAndPeriod(
        @Param("lecturerId") UUID lecturerId,
        @Param("periodStart") LocalDateTime periodStart,
        @Param("periodEnd") LocalDateTime periodEnd
    );
    
}
