package com.crmlite.web.forms;

import com.crmlite.api.lead.entities.LeadForm;
import com.crmlite.api.organization.entities.Organization;

public record FormWrapper(LeadForm form, Organization organization) {   

}
