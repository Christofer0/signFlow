package com.brillian.signflow.repo;

import com.brillian.signflow.model.entities.EmailQueue;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface EmailQueueRepository extends JpaRepository<EmailQueue, UUID> {

    // Get pending emails ready to send
    @Query("SELECT e FROM EmailQueue e " +
           "WHERE e.status = 'PENDING' " +
           "AND e.scheduledAt <= :now " +
           "ORDER BY e.createdAt ASC")
    List<EmailQueue> findPendingEmails(@Param("now") LocalDateTime now, Pageable pageable);

    // Get failed emails that can be retried
    @Query("SELECT e FROM EmailQueue e " +
           "WHERE e.status = 'FAILED' " +
           "AND e.retryCount < e.maxRetries " +
           "ORDER BY e.createdAt ASC")
    List<EmailQueue> findFailedEmailsForRetry(Pageable pageable);

    // Mark as sent
    @Modifying
    @Query("UPDATE EmailQueue e " +
           "SET e.status = 'SENT', e.sentAt = :sentAt " +
           "WHERE e.id = :id")
    void markAsSent(@Param("id") UUID id, @Param("sentAt") LocalDateTime sentAt);

    // Mark as failed
    @Modifying
    @Query("UPDATE EmailQueue e " +
           "SET e.status = 'FAILED', e.errorMessage = :error, e.retryCount = e.retryCount + 1 " +
           "WHERE e.id = :id")
    void markAsFailed(@Param("id") UUID id, @Param("error") String error);

    // Count pending
    Long countByStatus(String status);
}