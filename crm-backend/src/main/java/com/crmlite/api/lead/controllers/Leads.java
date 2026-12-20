package com.crmlite.api.lead.controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.crmlite.common.Constant;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.lead.dto.LeadDTO;
import com.crmlite.api.lead.dto.LeadPreviewDTO;
import com.crmlite.api.lead.dto.LeadRequest;
import com.crmlite.api.lead.dto.ChangeLeadStatusRequest;
import com.crmlite.api.lead.dto.LeadStatusHistoryDTO;
import com.crmlite.api.lead.services.LeadService;

@RestController
@RequestMapping(Constant.API_PATH + "/organizations/{organizationId}/leads")
public class Leads {

    private final LeadService leadService;

    public Leads(LeadService leadService) {
        this.leadService = leadService;
    }

    @PostMapping
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<LeadDTO> createLead(
            @PathVariable String organizationId,
            @RequestBody LeadRequest request,
            @AuthenticationPrincipal CrmUserDetails user
    ) {
        LeadDTO lead = leadService.createByUser(request, organizationId, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(lead);
    }

    // Lead list requests return the preview projection rather than the Lead entity.
    @GetMapping
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<Page<LeadPreviewDTO>> getLeads(
            @PathVariable String organizationId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize,
            @RequestParam(name = "myleads", defaultValue = "false") boolean myLeads,
            @AuthenticationPrincipal CrmUserDetails user
    ) {
        if (page < 0 || pageSize < 1 || pageSize > 100) {
            return ResponseEntity.badRequest().build();
        }

        Pageable pageable = PageRequest.of(page, pageSize,
                Sort.by("createdAt").descending().and(Sort.by("id").ascending()));
        return ResponseEntity.ok(leadService.getLeads(
                organizationId,
                pageable,
                myLeads,
                user));
    }

    @GetMapping("/{leadId}")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<LeadDTO> getLead(
            @PathVariable String organizationId,
            @PathVariable String leadId,
            @AuthenticationPrincipal CrmUserDetails user
    ) {
        return ResponseEntity.ok(leadService.getLead(leadId, organizationId, user));
    }

    @PutMapping("/{leadId}")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<LeadDTO> updateLead(
            @PathVariable String organizationId,
            @PathVariable String leadId,
            @RequestBody LeadRequest request,
            @AuthenticationPrincipal CrmUserDetails user
    ) {
        return ResponseEntity.ok(leadService.update(leadId, request, organizationId, user));
    }

    @PatchMapping("/{leadId}/status")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<LeadStatusHistoryDTO> changeLeadStatus(
            @PathVariable String organizationId,
            @PathVariable String leadId,
            @Valid @RequestBody ChangeLeadStatusRequest request,
            @AuthenticationPrincipal CrmUserDetails user
    ) {
        return ResponseEntity.ok(leadService.changeStatus(leadId, organizationId, request.status(), user));
    }

    @GetMapping("/{leadId}/status-history")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<Page<LeadStatusHistoryDTO>> getLeadStatusHistory(
            @PathVariable String organizationId,
            @PathVariable String leadId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize,
            @AuthenticationPrincipal CrmUserDetails user
    ) {
        if (page < 0 || pageSize < 1 || pageSize > 100) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(leadService.getStatusHistory(
                leadId, organizationId, page, pageSize, user));
    }

    @DeleteMapping("/{leadId}")
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public ResponseEntity<Void> deleteLead(
            @PathVariable String organizationId,
            @PathVariable String leadId,
            @AuthenticationPrincipal CrmUserDetails user
    ) {
        leadService.remove(leadId, organizationId, user);
        return ResponseEntity.noContent().build();
    }
}
