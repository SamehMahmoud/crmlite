package com.crmlite.api.organization.dto;

import java.time.Instant;

import com.crmlite.api.auth.entities.User;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.organization.entities.MembershipInvitation;
import com.crmlite.api.organization.entities.UserOrg;


public record OrgMembershipInvitationDTO(
    String invitationId,
    String inviteeEmail,
    String inviteeUserId,
    String inviteeUserName,
    UserOrg.UserRole role,
    String invitorUserId,
    String invitorName,
    Instant createdAt,
    Instant expirationDate,
    MembershipInvitation.InvitationStatus status
) {

     
    public static OrgMembershipInvitationDTO fromEntity(MembershipInvitation invitation,User inviteeUser, CrmUserDetails invitor){
        
        String inviteeUserName = inviteeUser != null ? inviteeUser.getUsername() : null;
        
        return new OrgMembershipInvitationDTO(
                        
                        invitation.getId(),
                        invitation.getInviteeEmail(),
                        invitation.getInviteeUserId(),
                        inviteeUserName,
                        invitation.getIntendedRole(),
                        
                        invitor.getId(),
                        invitor.getUsername(),
                        
                        invitation.getCreatedAt(),
                        invitation.getExpiresAt(),
                        invitation.getStatus()
                   );
    }

    


}
