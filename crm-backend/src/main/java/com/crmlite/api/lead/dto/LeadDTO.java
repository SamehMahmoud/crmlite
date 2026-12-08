package com.crmlite.api.lead.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.lead.entities.Lead;
import com.crmlite.api.lead.entities.LeadSource;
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

    public static LeadDTO fromEntity(Lead lead, LeadSource leadSource, CrmUserDetails createdBy) {
        return new LeadDTO(
                lead.getId(),
                lead.getName(),
                lead.getStatus(),
                lead.getJobTitle(),
                lead.getCompanyName(),
                lead.getPhone(),
                lead.getEmail(),
                lead.getWebsite(),
                lead.getCreatedBy(),
                lead.getCreatedAt(),
                leadSource == null ? null : leadSource.getId(),
                leadSource == null ? null : new LeadSourceDTO(leadSource.getName(), leadSource.getType()),
                lead.getBudget(),
                lead.getExtraFields(),
                lead.getAssigneeUserId(),
                createdBy == null ? null : createdBy.getUsername(),
                null
        );
    }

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
