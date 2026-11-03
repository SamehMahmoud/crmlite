package com.sameh.crm.backend.domains.audit.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.sameh.crm.backend.domains.audit.entities.AuditLog;
import com.sameh.crm.backend.domains.audit.event.Auditable;
import com.sameh.crm.backend.domains.audit.repos.AuditLogRepository;

@Component
public class AuditLogWriter {

    private AuditLogRepository repository;

    @Autowired
    public AuditLogWriter(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void writeEvent(Auditable auditable){
        AuditLog audit = auditable.toAuditLog();
        this.repository.save(audit);
    }



}
