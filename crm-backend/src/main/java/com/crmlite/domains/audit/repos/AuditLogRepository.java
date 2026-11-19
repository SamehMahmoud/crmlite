package com.crmlite.domains.audit.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crmlite.domains.audit.entities.AuditLog;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, String> {
}
