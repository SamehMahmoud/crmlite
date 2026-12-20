package com.crmlite.api.lead.events;

import java.time.Instant;

import com.crmlite.api.lead.entities.Lead;

public record LeadAssignmentEvent(Lead lead, Instant time) {

}
