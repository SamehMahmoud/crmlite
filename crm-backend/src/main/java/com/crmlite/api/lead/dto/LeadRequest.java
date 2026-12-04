package com.crmlite.api.lead.dto;


import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;


/** Data accepted by lead services. Organization ownership is supplied separately. */
public class LeadRequest {

    private String name;
    private String jobTitle;
    private String phone;
    private String email;
    private String website;
    private String companyName;
    private BigDecimal budget;
    private Map<String, String> extraAttributes = new LinkedHashMap<>();
    private String intrest;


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

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }

    public Map<String, String> getExtraAttributes() { return extraAttributes; }
    public void setExtraAttributes(Map<String, String> extraAttributes) {
        this.extraAttributes = extraAttributes == null ? new LinkedHashMap<>() : extraAttributes;
    }

    public String getIntrest() {
        return intrest;
    }
    public void setIntrest(String intrest) {
        this.intrest = intrest;
    }

}
