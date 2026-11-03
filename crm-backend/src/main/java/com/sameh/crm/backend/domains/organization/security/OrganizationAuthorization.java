package com.sameh.crm.backend.domains.organization.security;

import java.util.Optional;
import java.util.Set;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import com.sameh.crm.backend.domains.auth.services.CrmUserDetails;
import com.sameh.crm.backend.domains.organization.entities.UserOrg;
import com.sameh.crm.backend.domains.organization.repos.UserOrgRepository;

@Component 
public class OrganizationAuthorization {

    private UserOrgRepository repository;

    public OrganizationAuthorization(UserOrgRepository repository){
        this.repository = repository;
    }

    public boolean hasAnyRole(String organizationId, Set<UserOrg.UserRole> roles){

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


    public boolean isOwner(String orgId){
        return hasAnyRole(orgId, Set.of(UserOrg.UserRole.OWNER));
    }

    public boolean isAdmin(String orgId){
        return hasAnyRole(orgId, Set.of(UserOrg.UserRole.ADMIN, UserOrg.UserRole.OWNER));
    }

    public boolean isMember(String orgId){
        return hasAnyRole(orgId, Set.of(UserOrg.UserRole.MEMBER, UserOrg.UserRole.ADMIN, UserOrg.UserRole.OWNER));
    }

    
    

}
