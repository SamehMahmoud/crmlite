package com.crmlite.api.lead.events;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.context.ApplicationEvent;

import com.crmlite.api.audit.entities.AuditLog;
import com.crmlite.api.audit.event.Auditable;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.lead.entities.LeadStatus;

public class LeadStatusChangedEvent extends ApplicationEvent implements Auditable {

    private final String leadId;
    private final String organizationId;
    private final LeadStatus oldStatus;
    private final LeadStatus newStatus;
    private final CrmUserDetails actor;
    private final Instant changedAt;

    public LeadStatusChangedEvent(Object source, String leadId, String organizationId, LeadStatus oldStatus,
            LeadStatus newStatus, CrmUserDetails actor, Instant changedAt) {
        super(source);
        this.leadId = leadId;
        this.organizationId = organizationId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.actor = actor;
        this.changedAt = changedAt;
    }

    @Override
    public AuditLog toAuditLog() {
        AuditLog auditLog = new AuditLog();
        auditLog.setOrgId(organizationId);
        auditLog.setActorUserId(actor.getId());
        auditLog.setAction("STATUS_CHANGE");
        auditLog.setResourceType("LEAD");
        auditLog.setResourceId(leadId);
        auditLog.setOccurredAt(changedAt);
        auditLog.setDescription("Lead status changed from " + oldStatus + " to " + newStatus);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("oldStatus", oldStatus == null ? null : oldStatus.name());
        details.put("newStatus", newStatus.name());
        auditLog.setDetails(details);
        return auditLog;
    }

    public LeadStatus oldStatus() { return oldStatus; }
    public LeadStatus newStatus() { return newStatus; }
}
