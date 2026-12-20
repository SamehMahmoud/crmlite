package com.crmlite.api.lead.events;

import org.springframework.context.ApplicationEvent;

import com.crmlite.common.CRUD;
import com.crmlite.api.audit.entities.AuditLog;
import com.crmlite.api.audit.event.Auditable;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.lead.entities.Lead;
import java.time.Instant;


public class LeadEvent extends ApplicationEvent implements Auditable {

    private Lead lead;
    private CrmUserDetails userDetails;
    private CRUD operation;

    public static final String SOURCE_TYPE = "LEAD";

    public LeadEvent(Object source, Lead lead, CrmUserDetails user, CRUD crud) {
        super(source);
        this.lead = lead;
        this.userDetails = user;
        this.operation = crud;
    }


    @Override
    public AuditLog toAuditLog() {
        AuditLog log = new AuditLog();
        log.setAction(this.operation.name());
        log.setActorUserId(this.userDetails.getId());
        log.setDescription("User " + this.userDetails.getUsername() + " performed " 
            + this.operation.name() + " on " + SOURCE_TYPE);
        log.setOccurredAt(Instant.now());
        log.setResourceId(lead.getId());
        log.setResourceType(SOURCE_TYPE);
        log.setOrgId(lead.getOrgId());
        //log.setDetails(Map.of("name", leadName == null ? "" : leadName));
        return log;
    }

    public Lead getLead() {
        return lead;
    }

    public CRUD getOperation() {
        return operation;
    }
}
