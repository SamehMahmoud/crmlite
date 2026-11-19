package com.crmlite.domains.auth.dto;

import com.crmlite.domains.auth.services.CrmUserDetails;

public class UserDetailsResponse {


    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String registrationDate;

    
    public UserDetailsResponse(CrmUserDetails details) {
        this.username = details.getUsername();
        this.firstName = details.getFirstName();
        this.lastName = details.getLastName();
        this.email = details.getEmail();
        this.phone = details.getPhone();
        this.registrationDate = details.getCreatedAt() == null ? null : details.getCreatedAt().toString();
    }
    

    public UserDetailsResponse() {
    }



    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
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
    public String getRegistrationDate() {
        return registrationDate;
    }
    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }
    

    

}
