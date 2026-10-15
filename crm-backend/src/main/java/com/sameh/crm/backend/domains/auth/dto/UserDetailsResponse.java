package com.sameh.crm.backend.domains.auth.dto;

import com.sameh.crm.backend.domains.auth.services.CrmUserDetails;

public class UserDetailsResponse {


    private String username;
    private String email;
    private String phone;
    private String registrationDate;

    
    public UserDetailsResponse(CrmUserDetails userDetails) {

        this(userDetails.getUsername(), userDetails.getEmail(), userDetails.getPhone() , userDetails.getCreatedAt().toString());

    }

    public UserDetailsResponse(String username, String email, String phone, String registrationDate) {
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.registrationDate = registrationDate;
    }

    

    public UserDetailsResponse() {
    }



    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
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
