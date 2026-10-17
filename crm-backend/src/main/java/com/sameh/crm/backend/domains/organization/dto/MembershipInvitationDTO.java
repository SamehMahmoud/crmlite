package com.sameh.crm.backend.domains.organization.dto;

import java.time.Instant;

import com.sameh.crm.backend.domains.organization.entities.MembershipInvitation;

public record MembershipInvitationDTO(
    String invitationId,
    String inviteeEmail,
    Instant expirationDate,
    String role
) {

    public static MembershipInvitationDTO fromEntity(MembershipInvitation invitation){
        return new MembershipInvitationDTO(invitation.getId(), invitation.getInviteeEmail()
        , invitation.getExpiresAt(), invitation.getIntendedRole().name());
    }


}
