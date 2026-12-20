package com.crmlite.api.lead.dto;

import com.crmlite.api.lead.entities.LeadStatus;

import jakarta.validation.constraints.NotNull;

public record ChangeLeadStatusRequest(@NotNull LeadStatus status) {
}
