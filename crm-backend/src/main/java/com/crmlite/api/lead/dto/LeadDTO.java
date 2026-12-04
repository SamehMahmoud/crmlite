package com.crmlite.api.lead.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import com.crmlite.api.lead.entities.LeadStatus;

public record LeadDTO(
        String id,
        String name,
        LeadStatus status,
        String orgId,
        String jobTitle,
        String companyName,
        String phone,
        String email,
        String website,
        String createdBy,
        Instant createdAt,
        String leadSourceId,
        String leadSourceName,
        String leadSourceType,
        BigDecimal budget,
        Map<String, String> extraFields,
        String assigneeUserId,
        String createdByUsername,
        String assigneeUsername
) {
}
