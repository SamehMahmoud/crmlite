package com.crmlite.api.audit.event;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.crmlite.api.audit.services.AuditLogService;

@Component
public class AuditEventListener {

    private AuditLogService service;

    @Autowired 
    public AuditEventListener(AuditLogService auditService) {
        this.service = auditService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAuditEvent(Auditable auditable){
        this.service.recordEvent(auditable);
    }



}
