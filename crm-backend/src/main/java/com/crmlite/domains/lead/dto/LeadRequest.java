package com.crmlite.domains.lead.dto;

import java.util.List;
import com.crmlite.domains.lead.entities.LeadSourceType;

/** Data accepted by lead services. Organization ownership is supplied separately. */
public class LeadRequest {

    private String name;
    private String jobTitle;
    private String phone;
    private String email;
    private String website;
    private String intrest;
    private LeadSourceType sourceType;


    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public LeadSourceType getSourceType() { return sourceType; }
    public void setSourceType(LeadSourceType sourceType) { this.sourceType = sourceType; }

    public String getIntrest() {
        return intrest;
    }
    public void setIntrest(String intrest) {
        this.intrest = intrest;
    }

}
