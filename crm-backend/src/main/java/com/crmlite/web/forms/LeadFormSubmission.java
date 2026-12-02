package com.crmlite.web.forms;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Values collected by a public lead form. Standard Lead properties have fixed
 * fields, while customer-defined form fields are kept in {@code extraFields}.
 */
public class LeadFormSubmission {

    private String name;
    private String email;
    private String phone;
    private String companyName;
    private String jobTitle;
    private String website;
    private String budget;
    private final Map<String, String> extraFields = new LinkedHashMap<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getBudget() {
        return budget;
    }

    public void setBudget(String budget) {
        this.budget = budget;
    }

    public Map<String, String> getExtraFields() {
        return extraFields;
    }

    public void setLeadFieldValue(String fieldName, String value) {
        switch (fieldName) {
            case "name" -> setName(value);
            case "email" -> setEmail(value);
            case "phone" -> setPhone(value);
            case "companyName" -> setCompanyName(value);
            case "jobTitle" -> setJobTitle(value);
            case "website" -> setWebsite(value);
            case "budget" -> setBudget(value);
            default -> throw new IllegalArgumentException("Unknown Lead field: " + fieldName);
        }
    }

}
