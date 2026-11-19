package com.crmlite.domains.organization.events;

import java.time.Instant;
import java.util.Map;

import org.springframework.context.ApplicationEvent;

import com.crmlite.domains.audit.entities.AuditLog;
import com.crmlite.domains.audit.event.Auditable;
import com.crmlite.domains.auth.services.CrmUserDetails;
import com.crmlite.domains.organization.entities.MembershipInvitation;

public class MembershipInvitationEvent extends ApplicationEvent implements Auditable {

    private MembershipInvitation invitation;

    private CrmUserDetails actor;

    public MembershipInvitationEvent(Object source, MembershipInvitation invitation, CrmUserDetails actor) {
		super(source);
        this.invitation = invitation;
		this.actor = actor;
	}

    public MembershipInvitation getInvitation() {
        return invitation;
    }

    @Override
    public AuditLog toAuditLog() {
        AuditLog log = new AuditLog();
        log.setAction(switch (invitation.getStatus()) {
            case PENDING -> "INVITATION_CREATED";
            case ACCEPTED -> "INVITATION_ACCEPTED";
            case REVOKED -> "INVITATION_REVOKED";
            case REJECTED -> "INVITATION_REJECTED";
            case EXPIRED -> "INVITATION_EXPIRED";
        });
        log.setActorUserId(actor == null ? invitation.getCreatedBy() : actor.getId());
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
