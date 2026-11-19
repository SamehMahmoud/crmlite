package com.crmlite.domains.organization.dto;

import java.time.Instant;

import com.crmlite.domains.organization.entities.UserOrg;

public record OrganizationMember(String userId, String username, String email, String phone, UserOrg.UserRole role, Instant joinedAt) {

}
