package com.sameh.crm.backend.domains.organization.controllers;

import java.util.Collection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sameh.crm.backend.domains.auth.services.CrmUserDetails;
import com.sameh.crm.backend.domains.organization.dto.InvitationAcceptanceResponse;
import com.sameh.crm.backend.domains.organization.dto.MembershipInvitationDTO;
import com.sameh.crm.backend.domains.organization.services.MembershipInvitationService;

@RestController 
@RequestMapping("/users/me/invitations")
public class Invitations {

    private MembershipInvitationService membershipInvitationService;

    @Autowired
    public Invitations(MembershipInvitationService service) {
        this.membershipInvitationService = service;
    }

    @GetMapping
    public ResponseEntity<Collection<MembershipInvitationDTO>> getMyInvitations(
        @RequestParam(name = "page", defaultValue = "0") int page, 
        @RequestParam(name = "pageSize", defaultValue = "10") int pageSize){
        CrmUserDetails userDetails = (CrmUserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Collection<MembershipInvitationDTO> results = this.membershipInvitationService.getUserActiveInvitations(userDetails.getId(),page, pageSize);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/{invitationId}") 
    public ResponseEntity<InvitationAcceptanceResponse> acceptInvitation(@PathVariable("invitationId") String invitationId){
        CrmUserDetails userDetails = (CrmUserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        InvitationAcceptanceResponse response = this.membershipInvitationService.acceptInivationByInvitee(userDetails, invitationId);
        return ResponseEntity.ok(response);
    }

    


}
