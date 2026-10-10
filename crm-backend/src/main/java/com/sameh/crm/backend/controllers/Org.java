package com.sameh.crm.backend.controllers;

import com.sameh.crm.backend.entities.Organization;
import com.sameh.crm.backend.models.OrganizationRequest;
import com.sameh.crm.backend.services.CrmUserDetails;
import com.sameh.crm.backend.services.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/organizations")
public class Org {

    private final OrganizationService organizationService;

    public Org(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping
    public ResponseEntity<Organization> createOrganization(
            @Valid @RequestBody OrganizationRequest request
    ) {
        CrmUserDetails userDetails = (CrmUserDetails) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        Organization organization = organizationService.createOrganization(request, userDetails);
        return ResponseEntity.status(HttpStatus.CREATED).body(organization);
    }

    @PutMapping("/{organizationId}")
    public ResponseEntity<Organization> updateOrganization(
            @PathVariable String organizationId,
            @Valid @RequestBody OrganizationRequest request
    ) {
        Organization organization = organizationService.updateOrganization(organizationId, request);
        return ResponseEntity.ok(organization);
    }

}
