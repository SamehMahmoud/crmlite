package com.crmlite.api.lead.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import com.crmlite.common.Constant;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.lead.dto.LeadFormDTO;
import com.crmlite.api.lead.dto.LeadFormPreviewDTO;
import com.crmlite.api.lead.dto.LeadFormRequest;
import com.crmlite.api.lead.services.LeadFormService;

@RestController
@RequestMapping(Constant.API_PATH + "/organizations/{organizationId}/forms")
public class LeadForms {

    private LeadFormService service;

    public LeadForms(LeadFormService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("@organizationAuthorization.isAdmin(#p2)")
    public ResponseEntity<LeadFormDTO> create(
        @AuthenticationPrincipal CrmUserDetails userDetails,
        @Valid @RequestBody LeadFormRequest request,
        @PathVariable("organizationId") String organizationId){

        LeadFormDTO result = this.service.createForm(organizationId, request, userDetails);
        return ResponseEntity.ok(result);
    }

    @GetMapping
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public ResponseEntity<List<LeadFormPreviewDTO>> getForms(
        @PathVariable("organizationId") String organizationId) {
        return ResponseEntity.ok(service.getForms(organizationId));
    }

    @GetMapping("/{formId}")
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public ResponseEntity<LeadFormDTO> getForm(
        @PathVariable("organizationId") String organizationId,
        @PathVariable("formId") String formId) {
        return ResponseEntity.ok(service.getForm(organizationId, formId));
    }

    @PutMapping("/{formId}")
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public ResponseEntity<LeadFormDTO> updateForm(
        @PathVariable("organizationId") String organizationId,
        @PathVariable("formId") String formId,
        @Valid @RequestBody LeadFormRequest request,
        @AuthenticationPrincipal CrmUserDetails userDetails) {
        return ResponseEntity.ok(service.updateForm(organizationId, formId, request, userDetails));
    }

    @DeleteMapping("/{formId}")
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public ResponseEntity<Void> deleteForm(
        @PathVariable("organizationId") String organizationId,
        @PathVariable("formId") String formId,
        @AuthenticationPrincipal CrmUserDetails userDetails) {
        service.deleteForm(organizationId, formId, userDetails);
        return ResponseEntity.noContent().build();
    }

}
