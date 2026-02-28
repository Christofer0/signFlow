package com.brillian.signflow.repo;

import com.brillian.signflow.model.entities.Request;
import com.brillian.signflow.model.enums.LogAction;
import com.brillian.signflow.model.enums.RequestStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RequestRepository extends JpaRepository<Request, UUID> {

    // Find by request number
    Optional<Request> findByRequestNumber(String requestNumber);

    // Find all by student ID
    @Query("SELECT r FROM Request r " +
           "LEFT JOIN FETCH r.student s " +
           "LEFT JOIN FETCH r.requestType " +
           "WHERE s.id = :studentId " +
           "ORDER BY r.createdAt DESC")
    Page<Request> findByStudentId(@Param("studentId") UUID studentId, Pageable pageable);

    // Find by current lecturer ID
    @Query("SELECT r FROM Request r " +
           "LEFT JOIN FETCH r.student s " +
           "LEFT JOIN FETCH r.requestType " +
           "WHERE r.currentLecturer.id = :lecturerId " +
           "ORDER BY r.createdAt DESC")
    Page<Request> findByCurrentLecturerId(@Param("lecturerId") UUID lecturerId, Pageable pageable);

    // Find pending requests for lecturer
    @Query("SELECT r FROM Request r " +
           "LEFT JOIN FETCH r.student s " +
           "LEFT JOIN FETCH r.requestType " +
           "WHERE r.currentLecturer.id = :lecturerId " +
           "AND r.status = :status " +
           "ORDER BY r.createdAt DESC")
    Page<Request> findByCurrentLecturerIdAndStatus(
        @Param("lecturerId") UUID lecturerId,
        @Param("status") RequestStatus status,
        Pageable pageable
    );

    // Find requests that will expire soon
    @Query("SELECT r FROM Request r " +
           "WHERE r.status IN ('PENDING', 'IN_PROGRESS') " +
           "AND r.expiredAt <= :expiryTime")
    List<Request> findRequestsNearExpiry(@Param("expiryTime") LocalDateTime expiryTime);

    // Find expired requests
    @Query("SELECT r FROM Request r " +
           "WHERE r.status IN ('PENDING', 'IN_PROGRESS') " +
           "AND r.expiredAt < :now")
    List<Request> findExpiredRequests(@Param("now") LocalDateTime now);

    // Count pending requests for lecturer
    @Query("SELECT COUNT(r) FROM Request r " +
           "WHERE r.currentLecturer.id = :lecturerId " +
           "AND r.status = 'PENDING'")
    Long countPendingByLecturerId(@Param("lecturerId") UUID lecturerId);

    // Count total requests by student
    Long countByStudentId(UUID studentId);

       
       @Query("""
       SELECT r FROM Request r
       LEFT JOIN FETCH r.student s
       LEFT JOIN FETCH r.requestType
       WHERE r.currentLecturer.id = :lecturerId
       AND r.status IN :statuses
       ORDER BY r.createdAt DESC
       """)
       Page<Request> findByCurrentLecturerIdAndStatusIn(
              @Param("lecturerId") UUID lecturerId,
              @Param("statuses") List<RequestStatus> statuses,
              Pageable pageable
       );

      @Query("SELECT r FROM Request r " +
       "WHERE r.status = :status " +
       "AND EXISTS ( " +
       "   SELECT 1 FROM RequestLog rl " +
       "   WHERE rl.request.id = r.id " +
       "   AND rl.lecturer.id = :lecturerId " +
       "   AND rl.action IN :statuses " +
       ") " +
       "ORDER BY r.createdAt DESC")
       Page<Request> findHistoryByLecturerAndStatus(
              @Param("lecturerId") UUID lecturerId,
              @Param("status") RequestStatus status,
              @Param("statuses") List<LogAction> statuses,
              Pageable pageable
       );

       // Search req
       @Query("SELECT r FROM Request r " +
              "JOIN r.student s " +
              "JOIN r.requestType rt " +
              "WHERE r.status = :status " +
              "AND ( " +
              "   LOWER(r.requestNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
              "   LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
              "   LOWER(rt.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
              ") " +
              "ORDER BY r.createdAt DESC")
       Page<Request> searchRequests(
       @Param("keyword") String keyword,
       @Param("status") RequestStatus status,
       Pageable pageable
       );

       @Query("SELECT r.status, COUNT(*) FROM Request r " +
              "WHERE r.student.id = :studentId " +
              "GROUP BY r.status")
       List<Object[]> findStatisticStudent(@Param("studentId") UUID studentId);
       
       @Query("SELECT r.status, COUNT(DISTINCT r.id) FROM RequestLog rl " +
              "JOIN rl.request r " +
              "WHERE rl.lecturer.id = :lecturerId " +
              "GROUP BY r.status")
       List<Object[]> findStatisticLecturer(@Param("lecturerId") UUID lecturerId);

       @Query(value = "SELECT AVG(EXTRACT(EPOCH FROM (completed_at - created_at)) / 86400) " +
               "FROM requests " +
               "WHERE student_id = :studentId " +
               "AND status = 'APPROVED'",
       nativeQuery = true)
       Double findAvgApprovalDays(@Param("studentId") UUID studentId);




       List<Request> findTop5ByStudentIdOrderByCreatedAtDesc(UUID studentId);
       
       
       @Query("""
       SELECT MONTH(r.createdAt), COUNT(r)
       FROM Request r
       WHERE r.createdAt >= :startDate
         AND r.createdAt < :endDate
       GROUP BY MONTH(r.createdAt)
       ORDER BY MONTH(r.createdAt)
       """)
       List<Object[]> countRequestsPerMonth(
              @Param("startDate") LocalDateTime startDate,
              @Param("endDate") LocalDateTime endDate
       );

       @Query("""
       SELECT DAY(r.createdAt), COUNT(r)
       FROM Request r
       WHERE r.createdAt >= :startDate
         AND r.createdAt < :endDate
       GROUP BY DAY(r.createdAt)
       ORDER BY DAY(r.createdAt)
       """)
       List<Object[]> countRequestsPerDay(
              @Param("startDate") LocalDateTime startDate,
              @Param("endDate") LocalDateTime endDate
       );

       @Query("""
              SELECT r.requestType.name, COUNT(r)
              FROM Request r
              GROUP BY r.requestType.name
              ORDER BY COUNT(r) DESC
              """)
       List<Object[]> countRequestsByType();

       @Query("""
              SELECT MONTH(r.createdAt),
                     COUNT(r),
                     SUM(CASE WHEN r.status = 'APPROVED' THEN 1 ELSE 0 END)
              FROM Request r
              WHERE r.createdAt >= :startDate
              AND r.createdAt < :endDate
              GROUP BY MONTH(r.createdAt)
              ORDER BY MONTH(r.createdAt)
              """)
       List<Object[]> getApprovalRatePerMonth(
              @Param("startDate") LocalDateTime startDate,
              @Param("endDate") LocalDateTime endDate
       );

      @Query(value = """
              SELECT 
              EXTRACT(MONTH FROM r.created_at) as month,
              AVG(EXTRACT(EPOCH FROM (r.completed_at - r.created_at)) / 3600) as avg_hours
              FROM requests r
              WHERE r.created_at >= :startDate
              AND r.created_at < :endDate
              AND r.completed_at IS NOT NULL
              GROUP BY EXTRACT(MONTH FROM r.created_at)
              ORDER BY EXTRACT(MONTH FROM r.created_at)
              """, nativeQuery = true)
       List<Object[]> getAvgProcessingTimePerMonth(
              @Param("startDate") LocalDateTime startDate,
              @Param("endDate") LocalDateTime endDate
       );

       /**
        * Find requests eligible for auto-approval scheduling
        * - Status = PENDING
        * - Workflow: single level (start = min = 3)
        * - Request type is auto-approvable
        * - Expires within 6-12 hours
        * - Not already scheduled
        */
       @Query("""
       SELECT r FROM Request r
       JOIN FETCH r.requestType rt
       JOIN FETCH rt.workflowTemplate wt
       LEFT JOIN FETCH r.student s
       LEFT JOIN FETCH r.currentLecturer
       WHERE r.status = 'PENDING'
       AND wt.startLevel = 3
       AND wt.minLevel = 3
       AND rt.autoApprovable = true
       AND r.expiredAt BETWEEN :from AND :to
       AND r.scheduledAction IS NULL
       """)
       List<Request> findRequestsForAutoApproval(
       @Param("from") LocalDateTime from,
       @Param("to") LocalDateTime to
       );

       /**
        * Find requests scheduled for auto-approval
        */
       @Query("""
       SELECT r FROM Request r
       JOIN FETCH r.requestType
       JOIN FETCH r.student
       LEFT JOIN FETCH r.currentLecturer
       WHERE r.scheduledAction = 'SCHEDULED_AUTO_APPROVE'
       AND r.scheduledAt <= :now
       AND r.status = 'PENDING'
       """)
       List<Request> findScheduledAutoApprovals(@Param("now") LocalDateTime now);

}
