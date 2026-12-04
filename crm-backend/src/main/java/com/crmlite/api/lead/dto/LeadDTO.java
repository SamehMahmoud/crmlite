package com.crmlite.api.lead.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import com.crmlite.api.lead.entities.LeadStatus;

public record LeadDTO(
        String id,
        String name,
        LeadStatus status,
        String jobTitle,
        String companyName,
        String phone,
        String email,
        String website,
        String createdBy,
        Instant createdAt,
        String leadSourceId,
        LeadSourceDTO leadSource,
        BigDecimal budget,
        Map<String, String> extraFields,
        String assigneeUserId,
        String createdByUsername,
        String assigneeUsername
) {

    public LeadDTO(
            String id,
            String name,
            LeadStatus status,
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
        this(
                id,
                name,
                status,
                jobTitle,
                companyName,
                phone,
                email,
                website,
                createdBy,
                createdAt,
                leadSourceId,
                leadSourceName == null && leadSourceType == null
                        ? null
                        : new LeadSourceDTO(leadSourceName, leadSourceType),
                budget,
                extraFields,
                assigneeUserId,
                createdByUsername,
                assigneeUsername
        );
    }
}
