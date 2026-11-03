package com.sameh.crm.backend.domains.audit.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sameh.crm.backend.domains.audit.entities.AuditLog;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, String> {
}
