package com.crmlite.api.lead.controllers;

import java.util.Collection;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crmlite.common.Constant;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.lead.dto.LeadStatusSummary;
import com.crmlite.api.lead.services.LeadService;

@RestController 
@RequestMapping(Constant.API_PATH + "/organizations/{organizationId}/summaries/leads")
public class LeadSummary {

    private LeadService leadService;

    public LeadSummary(LeadService leadService){
        this.leadService = leadService;
    }

    @GetMapping
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<Collection<LeadStatusSummary>> getLeadSummaries(
        @PathVariable("organizationId") String organizationId,
        @AuthenticationPrincipal CrmUserDetails userDetails){

        Collection<LeadStatusSummary> statusSummaries = this.leadService.getSummries(organizationId, userDetails);
        return ResponseEntity.ok(statusSummaries);
    }

}
