package com.sameh.crm.backend.domains.organization.events;

import org.springframework.context.ApplicationEvent;

import com.sameh.crm.backend.domains.organization.entities.MembershipInvitation;

public class MembershipInvitationEvent extends ApplicationEvent {

    private MembershipInvitation invitation;

    public MembershipInvitationEvent(Object source, MembershipInvitation invitation) {
		super(source);
        this.invitation = invitation;
	}

    public MembershipInvitation getInvitation() {
        return invitation;
    }

}
