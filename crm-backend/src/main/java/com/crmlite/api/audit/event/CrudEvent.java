package com.crmlite.api.audit.event;

import java.time.Instant;

import org.springframework.context.ApplicationEvent;

import com.crmlite.common.CRUD;
import com.crmlite.api.audit.entities.AuditLog;
import com.crmlite.api.auth.services.CrmUserDetails;

public class CrudEvent extends ApplicationEvent implements Auditable {

    private CrmUserDetails actor;
    private CRUD operation;
    private String sourceType;
    private Instant eventDate;

    public CrudEvent(Object source, CrmUserDetails crmUserDetails, CRUD crud, String sourceType) {
        super(source);
        this.actor = crmUserDetails;
        this.operation = crud;
        this.sourceType = sourceType;
        this.eventDate = Instant.now();
    }

    public CrudEvent(Object source, CrmUserDetails crmUserDetails, CRUD crud, String sourceType, Instant date) {
        super(source);
        this.actor = crmUserDetails;
        this.operation = crud;
        this.sourceType = sourceType;
        this.eventDate = date;
    }

    @Override
    public AuditLog toAuditLog() {
        AuditLog log = new AuditLog();
        log.setAction(operation.name());
        log.setActorUserId(actor == null ? null : actor.getId());
        log.setResourceType(sourceType);
        log.setOccurredAt(eventDate);
        return log;
    }

}
