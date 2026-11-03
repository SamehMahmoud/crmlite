package com.sameh.crm.backend.domains.organization.events;

import java.time.Instant;
import java.util.Map;

import org.springframework.context.ApplicationEvent;

import com.sameh.crm.backend.domains.audit.entities.AuditLog;
import com.sameh.crm.backend.domains.audit.event.Auditable;
import com.sameh.crm.backend.domains.organization.entities.MembershipInvitation;

public class MembershipInvitationAcceptanceEvent extends ApplicationEvent implements Auditable{

    private MembershipInvitation invitation;

    public MembershipInvitationAcceptanceEvent(Object source, MembershipInvitation invitation ) {
        super(source);
        this.invitation = invitation;
    }

    public MembershipInvitation getMembershipInvitation() {
        return invitation;
    }

    @Override
    public AuditLog toAuditLog() {
        AuditLog log = new AuditLog();
        log.setAction("INVITATION_ACCEPTED");
        log.setActorUserId(this.invitation.getInviteeUserId());
        log.setDescription("User " + this.invitation.getInviteeEmail() + "' accepted invitation to join an organization '" + invitation.getOrgId());
        log.setOccurredAt(Instant.now());
        log.setResourceId(this.invitation.getId());
        log.setResourceType("ORGANIZATION_INVITATION");
        log.setOrgId(invitation.getOrgId());
        return log;
    }

}
