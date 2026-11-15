package com.sameh.crm.backend.domains.lead.events;

import com.sameh.crm.backend.domains.lead.entities.Lead;

public class LeadCreatedEvent extends LeadAuditEvent {

    public LeadCreatedEvent(Object source, Lead lead) {
        super(source, lead);
    }

    @Override
    protected String action() { return "LEAD_CREATED"; }

    @Override
    protected String description() { return "Created"; }
}
