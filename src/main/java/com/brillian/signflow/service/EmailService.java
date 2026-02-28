package com.brillian.signflow.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brillian.signflow.model.entities.EmailQueue;
import com.brillian.signflow.model.entities.Request;
import com.brillian.signflow.repo.EmailQueueRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;
    private final EmailQueueRepository emailQueueRepository;
    
    @Async
    public void sendStatusChangeEmail(Request request) {

        String email = request.getStudent().getUser().getEmail();
        String status = request.getStatus().name();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Update Status Request");
        message.setText(
                "Halo,\n\n" +
                "Status request Anda telah berubah menjadi: " + status + "\n\n" +
                "Terima kasih."
        );

        mailSender.send(message);
    }

    

    /**
     * Queue email for batch sending
     */
    @Transactional
    public void queueEmail(String toEmail, String subject, String body) {
        queueEmail(toEmail, subject, body, null, null);
    }

    /**
     * Queue email with template and context
     */
    @Transactional
    public void queueEmail(
            String toEmail, 
            String subject, 
            String body, 
            String templateName, 
            Map<String, Object> context) {
        
        EmailQueue email = EmailQueue.builder()
                .toEmail(toEmail)
                .subject(subject)
                .body(body)
                .templateName(templateName)
                .context(context)
                .status("PENDING")
                .scheduledAt(LocalDateTime.now())
                .build();

        emailQueueRepository.save(email);
        
        log.info("Email queued for: {}, Subject: {}", toEmail, subject);
    }

    /**
     * Process batch emails (called by scheduler)
     */
    @Transactional
    public int processBatchEmails(int batchSize) {
        log.info("Processing batch emails, batch size: {}", batchSize);

        List<EmailQueue> emails = emailQueueRepository.findPendingEmails(
            LocalDateTime.now(),
            PageRequest.of(0, batchSize)
        );

        int successCount = 0;
        int failCount = 0;

        for (EmailQueue email : emails) {
            try {
                // Send email (implement actual sending here)
                sendEmail(email);
                
                // Mark as sent
                emailQueueRepository.markAsSent(email.getId(), LocalDateTime.now());
                successCount++;
                
                log.info("Email sent to: {}", email.getToEmail());
                
            } catch (Exception e) {
                log.error("Failed to send email to: {}", email.getToEmail(), e);
                emailQueueRepository.markAsFailed(email.getId(), e.getMessage());
                failCount++;
            }
        }

        log.info("Batch email processing completed. Success: {}, Failed: {}", successCount, failCount);

        return successCount;
    }

    /**
     * Retry failed emails
     */
    @Transactional
    public int retryFailedEmails(int batchSize) {
        log.info("Retrying failed emails, batch size: {}", batchSize);

        List<EmailQueue> emails = emailQueueRepository.findFailedEmailsForRetry(
            PageRequest.of(0, batchSize)
        );

        int successCount = 0;

        for (EmailQueue email : emails) {
            try {
                sendEmail(email);
                emailQueueRepository.markAsSent(email.getId(), LocalDateTime.now());
                successCount++;
                
                log.info("Retry successful for email to: {}", email.getToEmail());
                
            } catch (Exception e) {
                log.error("Retry failed for email to: {}", email.getToEmail(), e);
                emailQueueRepository.markAsFailed(email.getId(), e.getMessage());
            }
        }

        log.info("Failed email retry completed. Success: {}", successCount);

        return successCount;
    }

    /**
     * Get pending email count
     */
    public Long getPendingEmailCount() {
        return emailQueueRepository.countByStatus("PENDING");
    }

    // ========================================
    // ACTUAL EMAIL SENDING
    // ========================================

    /**
     * Send email using mail service
     * TODO: Implement with Spring Mail or external service (SendGrid, AWS SES)
     */
    // private void sendEmail(EmailQueue email) throws Exception {
    //     // OPTION 1: Console log (for testing)
    //     log.info("📧 Sending email:");
    //     log.info("   To: {}", email.getToEmail());
    //     log.info("   Subject: {}", email.getSubject());
    //     log.info("   Body: {}", email.getBody());

    //     // OPTION 2: Spring Mail (add dependency first)
    //     /*
    //     MimeMessage message = mailSender.createMimeMessage();
    //     MimeMessageHelper helper = new MimeMessageHelper(message, true);
        
    //     helper.setTo(email.getToEmail());
    //     helper.setSubject(email.getSubject());
    //     helper.setText(email.getBody(), true); // true = HTML
        
    //     mailSender.send(message);
    //     */

    //     // OPTION 3: External service (SendGrid, AWS SES)
    //     /*
    //     SendGrid sg = new SendGrid(sendGridApiKey);
    //     Request request = new Request();
    //     // ... configure SendGrid request
    //     Response response = sg.api(request);
    //     */

    //     // Simulate delay
    //     Thread.sleep(100);
    // }

    private void sendEmail(EmailQueue email) throws Exception {

        log.info("📧 REAL SMTP SEND START");
        log.info("   To: {}", email.getToEmail());

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("brilliancw30@gmail.com"); 
        // HARUS sama dengan spring.mail.username

        message.setTo(email.getToEmail());
        message.setSubject(email.getSubject());
        message.setText(email.getBody());

        mailSender.send(message);

        log.info("📧 REAL SMTP SEND SUCCESS");
    }

    /**
     * Helper: Queue notification email for request approval
     */
    public void queueRequestNotificationEmail(
            String toEmail, 
            String userName,
            String requestNumber,
            String action) {
        
        String subject = String.format("Request %s - %s", requestNumber, action);
        String body = String.format(
            "Dear %s,\n\n" +
            "Your request #%s has been %s.\n\n" +
            "Please check the system for more details.\n\n" +
            "Best regards,\n" +
            "Academic Workflow System",
            userName, requestNumber, action.toLowerCase()
        );

        queueEmail(toEmail, subject, body);
    }
}


