package com.brillian.signflow.repo;


import org.springframework.data.jpa.repository.JpaRepository;

import com.brillian.signflow.model.entities.AuditLog;

import java.util.List;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    List<AuditLog> findByNomorInduk(String nomorInduk);

    List<AuditLog> findByAction(String action);
}
