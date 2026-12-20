package com.crmlite.api.organization.security;

import java.util.Optional;
import java.util.Set;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.organization.entities.UserOrg;
import com.crmlite.api.organization.entities.UserOrg.UserRole;
import com.crmlite.api.organization.repos.UserOrgRepository;

@Service 
public class OrganizationAuthorization {

    private UserOrgRepository repository;

    public OrganizationAuthorization(UserOrgRepository repository){
        this.repository = repository;
    }

    //@Transactional(readOnly = true)
    private boolean hasAnyRole(String organizationId, Set<UserOrg.UserRole> roles){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if(authentication == null || !authentication.isAuthenticated())
            return false;

        if(!(authentication.getPrincipal() instanceof CrmUserDetails))
            return false;

        CrmUserDetails userDetails = (CrmUserDetails)authentication.getPrincipal();

        String userId = userDetails.getId();

        if(userId == null || organizationId == null)
            return false;

        
        Optional<UserOrg.UserRole> roleOpt = this.repository.findRole(organizationId, userId);

        if(roleOpt.isEmpty())
            return false;

        
        return roleOpt.filter(roles::contains).isPresent();

    }


    @Transactional(readOnly = true)
    public boolean isOwner(String orgId){
        return hasAnyRole(orgId, Set.of(UserOrg.UserRole.OWNER));
    }

    @Transactional(readOnly = true)
    public boolean isAdmin(String orgId){
        return hasAnyRole(orgId, Set.of(UserOrg.UserRole.ADMIN, UserOrg.UserRole.OWNER));
    }

    @Transactional(readOnly = true)
    public boolean isMember(String orgId){
        return hasAnyRole(orgId, Set.of(UserOrg.UserRole.MEMBER, UserOrg.UserRole.ADMIN, UserOrg.UserRole.OWNER));
    }


    @Transactional(readOnly = true)
    public Optional<UserOrg.UserRole> getUserRole(String orgId, String userId){
        return this.repository.findRole(orgId, userId);
    }

    
    

}
