package com.sameh.crm.backend.domains.organization.dto;

import java.time.Instant;

public class MembershipInvitationResponse {

    private String invitationId;
    private String inviteeEmail;
    private Instant expirationDate;

    
    public MembershipInvitationResponse() {
    }

    public MembershipInvitationResponse(String invitationId, String inviteeEmail, Instant expirationDate) {
        this.invitationId = invitationId;
        this.inviteeEmail = inviteeEmail;
        this.expirationDate = expirationDate;
    }

    public String getInvitationId() {
        return invitationId;
    }
    public void setInvitationId(String invitationId) {
        this.invitationId = invitationId;
    }
    public String getInviteeEmail() {
        return inviteeEmail;
    }
    public void setInviteeEmail(String inviteeEmail) {
        this.inviteeEmail = inviteeEmail;
    }
    public Instant getExpirationDate() {
        return expirationDate;
    }
    public void setExpirationDate(Instant expirationDate) {
        this.expirationDate = expirationDate;
    }

    


}
