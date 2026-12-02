package com.crmlite.api.organization.dto;

import java.time.Instant;

import com.crmlite.api.organization.entities.UserOrg;

public record OrganizationMember(String userId, String username, String email, String phone, UserOrg.UserRole role, Instant joinedAt) {

}
