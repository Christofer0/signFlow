package com.brillian.signflow.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.brillian.signflow.model.entities.AuditLog;
import com.brillian.signflow.repo.AuditLogRepository;


@Service
@Async
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String nomorInduk,
                    String action,
                    String description,
                    String ipAddress,
                    String endpoint,
                    String method) {

        AuditLog log = new AuditLog();
        log.setNomorInduk(nomorInduk);
        log.setAction(action);
        log.setDescription(description);
        log.setIpAddress(ipAddress);
        log.setEndpoint(endpoint);
        log.setMethod(method);

        auditLogRepository.save(log);
    }
}
