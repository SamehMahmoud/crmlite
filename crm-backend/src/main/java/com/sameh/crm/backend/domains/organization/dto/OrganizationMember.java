package com.sameh.crm.backend.domains.organization.dto;

import java.time.Instant;

import com.sameh.crm.backend.domains.organization.entities.UserOrg;

public record OrganizationMember(String userId, String username, String email, String phone, UserOrg.UserRole role, Instant joinedAt) {

}
