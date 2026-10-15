package com.sameh.crm.backend.domains.organization.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OrganizationRequest {

    @NotBlank(message = "Organization name can't be blank")
    @Size(max = 50, message = "Organization name can't exceed 50 characters")
    private String name;

    @NotBlank(message = "Organization email can't be blank")
    @Email(message = "Invalid organization email")
    @Size(max = 50, message = "Organization email can't exceed 50 characters")
    private String email;

    @Size(max = 50, message = "Phone can't exceed 50 characters")
    private String phone;

    @Size(max = 100, message = "Business category can't exceed 100 characters")
    private String businessCategory;

    @Size(max = 255, message = "Website can't exceed 255 characters")
    private String website;

    @Size(max = 255, message = "Address can't exceed 255 characters")
    private String address;

    @Size(max = 60, message = "Country can't exceed 60 characters")
    private String country;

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

    public String getBusinessCategory() {
        return businessCategory;
    }

    public void setBusinessCategory(String businessCategory) {
        this.businessCategory = businessCategory;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
