package com.crmlite.api.lead.dto;

import java.time.Instant;

import com.crmlite.api.lead.entities.LeadStatus;

public record LeadStatusHistoryDTO(
        String id,
        String leadId,
        LeadStatus oldStatus,
        LeadStatus newStatus,
        String changedBy,
        Instant changedAt
) {}
