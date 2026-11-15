package com.sameh.crm.backend.domains.lead.events;

import com.sameh.crm.backend.domains.audit.entities.AuditLog;
import com.sameh.crm.backend.domains.audit.event.Auditable;
import com.sameh.crm.backend.domains.lead.entities.Lead;
import org.springframework.context.ApplicationEvent;

import java.time.Instant;
import java.util.Map;

abstract class LeadAuditEvent extends ApplicationEvent implements Auditable {

    private final String leadId;
    private final String leadName;
    private final String orgId;
    private final String actorId;

    protected LeadAuditEvent(Object source, Lead lead) {
        this(source, lead.getId(), lead.getName(), lead.getOrgId(), lead.getCreatedBy());
    }

    protected LeadAuditEvent(Object source, String leadId, String leadName, String orgId, String actorId) {
        super(source);
        this.leadId = leadId;
        this.leadName = leadName;
        this.orgId = orgId;
        this.actorId = actorId;
    }

    protected abstract String action();
    protected abstract String description();

    @Override
    public AuditLog toAuditLog() {
        AuditLog log = new AuditLog();
        log.setAction(action());
        log.setActorUserId(actorId);
        log.setDescription(description() + " lead '" + (leadName == null ? leadId : leadName) + "'");
        log.setOccurredAt(Instant.now());
        log.setResourceId(leadId);
        log.setResourceType("LEAD");
        log.setOrgId(orgId);
        log.setDetails(Map.of("name", leadName == null ? "" : leadName));
        return log;
    }
}
