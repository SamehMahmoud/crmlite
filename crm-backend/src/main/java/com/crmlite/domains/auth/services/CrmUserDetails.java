package com.crmlite.domains.auth.services;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.crmlite.domains.auth.entities.User;
import com.crmlite.domains.auth.entities.User.UserStatus;


public class CrmUserDetails implements UserDetails {


    private String id;
    private String username;
    private String password;
    private boolean enabled;

    private String email;
    private String phone;
    private Instant createdAt;

    private String firstName;
    private String lastName;

    

    public CrmUserDetails(User userEntity) {
        this.id = userEntity.getId();
        this.enabled = userEntity.getStatus() == UserStatus.ACTIVE;
        this.username = userEntity.getUsername();
        this.password = userEntity.getPasswordHash();

        this.email = userEntity.getEmail();
        this.phone = userEntity.getPhone();
        this.createdAt = userEntity.getCreatedAt();
        this.firstName = userEntity.getFirstName();
        this.lastName = userEntity.getLastName();
    }

    
 
    public CrmUserDetails(String id, String username, String password, boolean enabled, String firstName, String lastName) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.enabled = enabled;
        this.firstName = firstName;
        this.lastName = lastName;
    }



    public CrmUserDetails() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.emptyList();
    }

    @Override
    public @Nullable String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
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



    public Instant getCreatedAt() {
        return createdAt;
    }



    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    
    

}
