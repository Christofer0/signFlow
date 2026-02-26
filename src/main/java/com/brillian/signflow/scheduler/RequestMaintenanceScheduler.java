package com.brillian.signflow.scheduler;

import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RequestMaintenanceScheduler {
    
    @PersistenceContext
    private EntityManager entityManager;

    // @Scheduled(cron = "0 0 * * * *")
    public void autoEscalateExpiredRequests() {
        try {
            log.info("⏰ Running auto-escalation...");

            entityManager
                .createNativeQuery("SELECT auto_escalate_expired_requests()")
                .getSingleResult();

            log.info("✅ Auto-escalation completed");
            
        } catch (Exception e) {
            log.error("❌ Auto-escalation failed", e);
        }
    }
    // @Scheduled(cron = "0 */5 * * * *")
    public void sendExpirationWarnings() {
        try {
            log.info("⏰ Running expiration warnings...");

            entityManager
                .createNativeQuery("SELECT send_expiration_warnings()")
                .executeUpdate();

            log.info("✅ Expiration warnings completed");
            
        } catch (Exception e) {
            log.error("❌ Expiration warnings failed", e);
        }
    }


}
