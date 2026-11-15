package com.sameh.crm.backend.domains.organization.dto;

import java.time.Instant;

import com.sameh.crm.backend.domains.organization.entities.UserOrg;



public record UserMembershipInvitationDTO(
    String invitationId,
    UserOrg.UserRole role,
    Instant createdAt,
    Instant expirationDate,
    String invitorUserId,
    String invitorUsername,
    String organizationId,
    String organizationName
) {


}
