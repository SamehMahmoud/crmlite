package com.crmlite.api.lead.events;

import java.time.Instant;
import java.util.Map;

import org.springframework.context.ApplicationEvent;

import com.crmlite.common.CRUD;
import com.crmlite.api.audit.entities.AuditLog;
import com.crmlite.api.audit.event.Auditable;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.lead.entities.LeadForm;

public class LeadFormEvent extends ApplicationEvent implements Auditable {

    private LeadForm form;
    private CRUD operation;
    private CrmUserDetails userDetails;

    public static final String RESOURCE_TYPE = "LEAD_FORM";

    public LeadFormEvent(Object source, LeadForm form, CrmUserDetails user, CRUD crud) {
        super(source);
        this.form = form;
        this.operation = crud;
        this.userDetails = user;
    }

    @Override
    public AuditLog toAuditLog() {
        String formName = form.getFormName() == null ? form.getId() : form.getFormName();

        AuditLog log = new AuditLog();
        log.setAction(operation.name());
        log.setActorUserId(userDetails.getId());
        log.setDescription("Lead form '" + formName + "' operation: " + operation.name());
        log.setOccurredAt(Instant.now());
        log.setResourceId(form.getId());
        log.setResourceType(RESOURCE_TYPE);
        log.setOrgId(form.getOrgId());
        log.setDetails(Map.of(
                "formName", form.getFormName() == null ? "" : form.getFormName(),
                "active", form.isActive(),
                "expiresAt", form.getExpiresAt() == null ? "" : form.getExpiresAt().toString()));
        return log;
    }

}
