package com.sameh.crm.backend.domains.lead.events;

import com.sameh.crm.backend.domains.lead.entities.Lead;

public class LeadUpdatedEvent extends LeadAuditEvent {

    public LeadUpdatedEvent(Object source, Lead lead) {
        super(source, lead);
    }

    @Override
    protected String action() { return "LEAD_UPDATED"; }

    @Override
    protected String description() { return "Updated"; }
}
