package com.crmlite.domains.lead.dto;

import com.crmlite.domains.lead.entities.LeadStatus;

public record LeadStatusSummary(LeadStatus status, long total) {

}
