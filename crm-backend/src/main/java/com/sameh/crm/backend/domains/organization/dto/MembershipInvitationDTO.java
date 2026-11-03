package com.sameh.crm.backend.domains.organization.dto;

import java.time.Instant;

import com.sameh.crm.backend.domains.organization.entities.MembershipInvitation;

public record MembershipInvitationDTO(
    String invitationId,
    String inviteeEmail,
    Instant createdAt,
    Instant expirationDate,
    String role,
    String status
) {

    public static MembershipInvitationDTO fromEntity(MembershipInvitation invitation){

        String status = getStatus(invitation);
        
        return new MembershipInvitationDTO( invitation.getId(),
                                            invitation.getInviteeEmail(),
                                            invitation.getCreatedAt(), 
                                            invitation.getExpiresAt(), 
                                            invitation.getIntendedRole().name(), 
                                            status
        );
    }

    private static String getStatus(MembershipInvitation invitation){

        if(invitation.getRevokedAt() != null)
            return "Revoked";

        if(invitation.getAcceptedAt() != null)
            return "Accepted";

        if(invitation.getExpiresAt().toEpochMilli() <= System.currentTimeMillis())
            return "Expired";

        return "Pending";

    }
    


}
