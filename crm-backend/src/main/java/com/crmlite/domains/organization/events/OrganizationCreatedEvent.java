package com.crmlite.domains.organization.events;

import java.time.Instant;
import java.util.Map;

import org.springframework.context.ApplicationEvent;

import com.crmlite.domains.audit.entities.AuditLog;
import com.crmlite.domains.audit.event.Auditable;
import com.crmlite.domains.organization.dto.OrganizationDTO;

public class OrganizationCreatedEvent extends ApplicationEvent implements Auditable {

    private OrganizationDTO organizationDTO;

    public OrganizationCreatedEvent(Object source, OrganizationDTO dto) {
        super(source);
        this.organizationDTO = dto;
    }

    @Override
    public AuditLog toAuditLog() {
        AuditLog log = new AuditLog();
        log.setAction("ORGANIZATION_CREATED");
        log.setActorUserId(organizationDTO.getCreatedBy());
        log.setDescription("Organization '" + organizationDTO.getName() + "' was created");
        log.setOccurredAt(Instant.now());
        log.setResourceId(organizationDTO.getId());
        log.setResourceType("ORGANIZATION");
        log.setOrgId(organizationDTO.getId());
        log.setDetails(Map.of("name", organizationDTO.getName()));
        return log;
    }

}
