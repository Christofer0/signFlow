package com.brillian.signflow.scheduler;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.brillian.signflow.model.entities.Request;
import com.brillian.signflow.model.entities.RequestLog;
import com.brillian.signflow.model.entities.Signature;
import com.brillian.signflow.model.enums.LogAction;
import com.brillian.signflow.model.enums.NotificationType;
import com.brillian.signflow.model.enums.RequestStatus;
import com.brillian.signflow.repo.RequestLogRepository;
import com.brillian.signflow.repo.RequestRepository;
import com.brillian.signflow.repo.SignatureRepository;
import com.brillian.signflow.service.EmailService;
import com.brillian.signflow.service.NotificationService;


import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AutoApprovalScheduler {

    private final RequestRepository requestRepository;
    private final RequestLogRepository requestLogRepository;
    private final SignatureRepository signatureRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    // ========================================
    // STEP 1: DETECT REQUESTS NEAR EXPIRATION
    // Runs every hour
    // ========================================

    @Scheduled(cron = "0 0 * * * *") // Every hour at minute 0
    @Transactional
    public void detectRequestsNearExpiration() {
        log.info("🔍 Checking requests near expiration for auto-approval scheduling...");

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = now.plusHours(6);
        LocalDateTime to = now.plusHours(12);

        // Find requests that:
        // 1. Status = PENDING
        // 2. Workflow: start_level = 3, min_level = 3 (single level)
        // 3. Request type: auto_approvable = true
        // 4. Expired in 6-12 hours
        // 5. Not already scheduled

        List<Request> requests = requestRepository.findRequestsForAutoApproval(from, to);

        log.info("Found {} requests eligible for auto-approval scheduling", requests.size());

        for (Request request : requests) {
            try {
                scheduleAutoApproval(request);
            } catch (Exception e) {
                log.error("Failed to schedule auto-approval for request {}", request.getId(), e);
            }
        }

        log.info("✅ Auto-approval detection completed");
    }

    /**
     * Schedule request for auto-approval
     */
    private void scheduleAutoApproval(Request request) {
        // Set scheduled action
        request.setScheduledAction("SCHEDULED_AUTO_APPROVE");
        
        // Schedule for 11 PM today
        LocalDateTime scheduledTime = LocalDateTime.now()
                .withHour(23)
                .withMinute(00)
                .withSecond(0);
        
        request.setScheduledAt(scheduledTime);
        
        requestRepository.save(request);

        log.info("Request {} scheduled for auto-approval at {}", 
                 request.getRequestNumber(), scheduledTime);

        // Notify student and lecturer
        String message = String.format(
            "Request #%s will be auto-approved at 11:00 PM today if not manually reviewed by Kaprodi. " +
            "This is because the request is approaching its deadline.",
            request.getRequestNumber()
        );

        // Notify student
        notificationService.notifyStudent(
            request.getStudent().getUser(),
            request,
            message,
            NotificationType.WARNING
        );

        // Notify lecturer
        if (request.getCurrentLecturer() != null) {
            notificationService.notifyLecturer(
                request.getCurrentLecturer().getUser(),
                request,
                "Urgent: " + message
            );
        }
    }

    // ========================================
    // STEP 2: AUTO-APPROVE AT 11 PM
    // Runs at 11:00 PM daily
    // ========================================

    @Scheduled(cron = "0 0 23 * * *") // Every day at 11 PM
    @Transactional
    public void processAutoApprovals() {
        log.info("🤖 Processing scheduled auto-approvals at 11 PM...");

        LocalDateTime now = LocalDateTime.now();

        // Get all requests scheduled for auto-approval
        List<Request> requests = requestRepository.findScheduledAutoApprovals(now);

        log.info("Found {} requests for auto-approval", requests.size());

        int successCount = 0;
        int failCount = 0;

        for (Request request : requests) {
            try {
                autoApproveRequest(request);
                successCount++;
            } catch (Exception e) {
                log.error("Failed to auto-approve request {}", request.getId(), e);
                failCount++;
                
                // Clear scheduled action on failure
                request.setScheduledAction(null);
                request.setScheduledAt(null);
                requestRepository.save(request);
            }
        }

        log.info("✅ Auto-approval completed. Success: {}, Failed: {}", successCount, failCount);
    }

    /**
     * Auto-approve a request
     */
    private void autoApproveRequest(Request request) {
        log.info("Auto-approving request: {}", request.getRequestNumber());

        LocalDateTime now = LocalDateTime.now();

        // 1. Create signature (system signature)
        Signature signature = Signature.builder()
                .request(request)
                .lecturer(request.getCurrentLecturer())
                .level(request.getCurrentLevel())
                .signedAt(now)
                .build();

        signatureRepository.save(signature);

        // 2. Calculate response duration
        long durationMinutes = ChronoUnit.MINUTES.between(request.getCreatedAt(), now);

        // 3. Create request log
        RequestLog log = RequestLog.builder()
                .request(request)
                .fromLevel(request.getCurrentLevel())
                .toLevel(null) // Final approval
                .lecturer(request.getCurrentLecturer())
                .action(LogAction.APPROVED)
                .note("Auto-approved by system due to approaching deadline (single-level workflow)")
                .responseDurationMinutes((int) durationMinutes)
                .build();

        requestLogRepository.save(log);

        // 4. Update request
        request.setStatus(RequestStatus.APPROVED);
        request.setCompletedAt(now);
        request.setLastActionAt(now);
        request.setScheduledAction(null);
        request.setScheduledAt(null);

        requestRepository.save(request);

        // 5. Queue email notification (will be sent at 6 AM)
        emailService.queueRequestNotificationEmail(
            request.getStudent().getUser().getEmail(),
            request.getStudent().getName(),
            request.getRequestNumber(),
            "AUTO-APPROVED"
        );

        // Send notification via WebSocket (real-time)
        notificationService.notifyStudent(
            request.getStudent().getUser(),
            request,
            String.format("Your request #%s has been automatically approved.", request.getRequestNumber()),
            NotificationType.SUCCESS
        );

        this.log.info("Request {} auto-approved successfully", request.getRequestNumber());
    }

    // ========================================
    // STEP 3: BATCH SEND EMAILS AT 6 AM
    // Runs at 6:00 AM daily
    // ========================================

    @Scheduled(cron = "0 0 6 * * *") // Every day at 6 AM
    public void sendBatchEmails() {
        log.info("📧 Starting batch email sending at 6 AM...");

        try {
            int batchSize = 100; // Send 100 emails per batch
            int totalSent = 0;

            // Process emails in batches until queue is empty
            while (emailService.getPendingEmailCount() > 0) {
                int sent = emailService.processBatchEmails(batchSize);
                totalSent += sent;

                if (sent < batchSize) {
                    break; // No more emails to send
                }

                // Pause between batches to avoid overwhelming mail server
                Thread.sleep(1000);
            }

            log.info("✅ Batch email sending completed. Total sent: {}", totalSent);

            // Retry failed emails
            emailService.retryFailedEmails(50);

        } catch (Exception e) {
            log.error("❌ Error during batch email sending", e);
        }
    }
}