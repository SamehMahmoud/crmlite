package com.sameh.crm.backend.domains.lead.dto;

import com.sameh.crm.backend.domains.lead.entities.LeadContactPoint;
import com.sameh.crm.backend.domains.lead.entities.LeadSourceType;
import java.util.List;

/** Data accepted by lead services. Organization ownership is supplied separately. */
public class LeadRequest {

    private String name;
    private String jobTitle;
    private LeadSourceType sourceType;
    private List<LeadContactPoint> contactInfo;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public LeadSourceType getSourceType() { return sourceType; }
    public void setSourceType(LeadSourceType sourceType) { this.sourceType = sourceType; }

    public List<LeadContactPoint> getContactInfo() { return contactInfo; }
    public void setContactInfo(List<LeadContactPoint> contactInfo) { this.contactInfo = contactInfo; }
}
