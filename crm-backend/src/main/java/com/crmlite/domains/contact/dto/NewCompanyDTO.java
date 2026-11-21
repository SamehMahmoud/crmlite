package com.crmlite.domains.contact.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class NewCompanyDTO {

    @NotBlank(message = "Company name can't be blank")
    @Size(max = 100, message = "Company name can't exceed 100 characters")
    private String name;

    @Size(max = 50, message = "Commercial number can't exceed 50 characters")
    private String commercialNumber;

    @Size(max = 50, message = "Tax number can't exceed 50 characters")
    private String taxNumber;

    @Size(max = 50, message = "Business category can't exceed 50 characters")
    private String businessCategory;

    @Size(max = 50, message = "SIC code can't exceed 50 characters")
    private String sicCode;

    @Size(max = 50, message = "Phone can't exceed 50 characters")
    private String phone;

    @Size(max = 50, message = "Fax can't exceed 50 characters")
    private String fax;

    @Email(message = "Invalid company email")
    @Size(max = 100, message = "Email can't exceed 100 characters")
    private String email;

    @Size(max = 100, message = "Website can't exceed 100 characters")
    private String website;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCommercialNumber() { return commercialNumber; }
    public void setCommercialNumber(String commercialNumber) { this.commercialNumber = commercialNumber; }

    public String getTaxNumber() { return taxNumber; }
    public void setTaxNumber(String taxNumber) { this.taxNumber = taxNumber; }

    public String getBusinessCategory() { return businessCategory; }
    public void setBusinessCategory(String businessCategory) { this.businessCategory = businessCategory; }

    public String getSicCode() { return sicCode; }
    public void setSicCode(String sicCode) { this.sicCode = sicCode; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getFax() { return fax; }
    public void setFax(String fax) { this.fax = fax; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
}
