package com.sameh.crm.backend.domains.organization.events;

import java.time.Instant;
import java.util.Map;

import org.springframework.context.ApplicationEvent;

import com.sameh.crm.backend.domains.audit.entities.AuditLog;
import com.sameh.crm.backend.domains.audit.event.Auditable;
import com.sameh.crm.backend.domains.auth.services.CrmUserDetails;
import com.sameh.crm.backend.domains.organization.dto.OrganizationDTO;

public class OrganizationDeactivatedEvent extends ApplicationEvent implements Auditable {

    private final OrganizationDTO organizationDTO;
    private CrmUserDetails actor;

    public OrganizationDeactivatedEvent(Object source, OrganizationDTO organizationDTO, CrmUserDetails actor) {
        super(source);
        this.organizationDTO = organizationDTO;
        this.actor = actor;
    }

    @Override
    public AuditLog toAuditLog() {
        AuditLog log = new AuditLog();
        log.setAction("ORGANIZATION_DEACTIVATED");
        log.setActorUserId(this.actor.getId());
        log.setDescription("Organization '" + organizationDTO.getName() + "' was deactivated");
        log.setOccurredAt(Instant.now());
        log.setResourceId(organizationDTO.getId());
        log.setResourceType("ORGANIZATION");
        log.setOrgId(organizationDTO.getId());
        log.setDetails(Map.of("name", organizationDTO.getName()));
        return log;
    }
}
