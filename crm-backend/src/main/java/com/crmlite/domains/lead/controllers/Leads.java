package com.crmlite.domains.lead.controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crmlite.domains.lead.dto.LeadRequest;
import com.crmlite.domains.lead.entities.Lead;
import com.crmlite.domains.lead.services.LeadService;

@RestController
@RequestMapping("/organizations/{organizationId}/leads")
public class Leads {

    private final LeadService leadService;

    public Leads(LeadService leadService) {
        this.leadService = leadService;
    }

    @PostMapping
    public ResponseEntity<Lead> createLead(
            @PathVariable String organizationId,
            @RequestBody LeadRequest request
    ) {
        Lead lead = leadService.create(request, organizationId);
        return ResponseEntity.status(HttpStatus.CREATED).body(lead);
    }

    @GetMapping
    public ResponseEntity<Page<Lead>> getLeads(
            @PathVariable String organizationId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize
    ) {
        if (page < 0 || pageSize < 1 || pageSize > 100) {
            return ResponseEntity.badRequest().build();
        }

        Pageable pageable = PageRequest.of(page, pageSize,
                Sort.by("createdAt").descending().and(Sort.by("id").ascending()));
        return ResponseEntity.ok(leadService.getLeads(organizationId, pageable));
    }

    @GetMapping("/{leadId}")
    public ResponseEntity<Lead> getLead(
            @PathVariable String organizationId,
            @PathVariable String leadId
    ) {
        return ResponseEntity.ok(leadService.getLead(leadId, organizationId));
    }

    @PutMapping("/{leadId}")
    public ResponseEntity<Lead> updateLead(
            @PathVariable String organizationId,
            @PathVariable String leadId,
            @RequestBody LeadRequest request
    ) {
        return ResponseEntity.ok(leadService.update(leadId, request, organizationId));
    }

    @DeleteMapping("/{leadId}")
    public ResponseEntity<Void> deleteLead(
            @PathVariable String organizationId,
            @PathVariable String leadId
    ) {
        leadService.remove(leadId, organizationId);
        return ResponseEntity.noContent().build();
    }
}
