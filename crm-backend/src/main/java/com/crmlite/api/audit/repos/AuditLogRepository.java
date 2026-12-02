package com.crmlite.api.audit.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crmlite.api.audit.entities.AuditLog;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, String> {
}
