package com.sameh.crm.backend.domains.organization.events;

import java.time.Instant;
import java.util.Map;

import org.springframework.context.ApplicationEvent;

import com.sameh.crm.backend.domains.audit.entities.AuditLog;
import com.sameh.crm.backend.domains.audit.event.Auditable;
import com.sameh.crm.backend.domains.organization.entities.MembershipInvitation;

public class MembershipInvitationEvent extends ApplicationEvent implements Auditable {

    private MembershipInvitation invitation;

    public MembershipInvitationEvent(Object source, MembershipInvitation invitation) {
		super(source);
        this.invitation = invitation;
	}

    public MembershipInvitation getInvitation() {
        return invitation;
    }

    @Override
    public AuditLog toAuditLog() {
        AuditLog log = new AuditLog();
        log.setAction("INVITATION_CREATED");
        log.setActorUserId(invitation.getCreatedBy());
        log.setDescription("User " + invitation.getCreatedBy() + " invited " + invitation.getInviteeEmail()
                + " to join organization '" + invitation.getOrgId() + "'");
        log.setOccurredAt(Instant.now());
        log.setResourceId(invitation.getId());
        log.setResourceType("ORGANIZATION_INVITATION");
        log.setOrgId(invitation.getOrgId());
        log.setDetails(Map.of(
                "inviteeEmail", invitation.getInviteeEmail(),
                "inviteeUserId", invitation.getInviteeUserId() == null ? "" : invitation.getInviteeUserId(),
                "intendedRole", invitation.getIntendedRole().name(),
                "expiresAt", invitation.getExpiresAt().toString()));
        return log;
    }

}
