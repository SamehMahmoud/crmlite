package com.crmlite.api.organization.dto;

import java.time.Instant;

import com.crmlite.api.organization.entities.UserOrg;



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
