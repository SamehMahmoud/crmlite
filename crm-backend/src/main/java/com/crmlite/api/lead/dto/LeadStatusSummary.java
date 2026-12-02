package com.crmlite.api.lead.dto;

import com.crmlite.api.lead.entities.LeadStatus;

public record LeadStatusSummary(LeadStatus status, long total) {

}
