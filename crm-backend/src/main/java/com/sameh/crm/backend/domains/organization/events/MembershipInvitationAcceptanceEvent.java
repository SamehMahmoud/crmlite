package com.sameh.crm.backend.domains.organization.events;

import org.springframework.context.ApplicationEvent;

import com.sameh.crm.backend.domains.organization.dto.InvitationAcceptanceResponse;

public class MembershipInvitationAcceptanceEvent extends ApplicationEvent{

    private InvitationAcceptanceResponse response;

    public MembershipInvitationAcceptanceEvent(Object source, InvitationAcceptanceResponse response ) {
        super(source);
        this.response = response;
    }

    public InvitationAcceptanceResponse getResponse() {
        return response;
    }

}
