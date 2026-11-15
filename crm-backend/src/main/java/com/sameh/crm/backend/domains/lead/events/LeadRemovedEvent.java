package com.sameh.crm.backend.domains.lead.events;

import com.sameh.crm.backend.domains.lead.entities.Lead;

public class LeadRemovedEvent extends LeadAuditEvent {

    public LeadRemovedEvent(Object source, Lead lead) {
        super(source, lead);
    }

    public LeadRemovedEvent(Object source, String leadId, String organizationId) {
        super(source, leadId, null, organizationId, null);
    }

    @Override
    protected String action() { return "LEAD_REMOVED"; }

    @Override
    protected String description() { return "Removed"; }
}
