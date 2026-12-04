package com.crmlite.api.lead.dto;

import java.time.Instant;

import com.crmlite.api.lead.entities.LeadStatus;

public record LeadPreviewDTO(
        String id,
        String name,
        String email,
        String phone,
        String jobTitle,
        String companyName,
        String website,
        LeadStatus status,
        String leadSourceName,
        String leadSourceType,
        Instant createdAt
) {
}
