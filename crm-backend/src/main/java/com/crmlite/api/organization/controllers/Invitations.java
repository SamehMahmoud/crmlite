package com.crmlite.api.organization.controllers;

import java.util.Collection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crmlite.common.Constant;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.organization.dto.UserMembershipInvitationDTO;
import com.crmlite.api.organization.services.MembershipInvitationService;

@RestController 
@RequestMapping(Constant.BASE_PATH + "/users/me/invitations")
public class Invitations {

    private MembershipInvitationService membershipInvitationService;

    @Autowired
    public Invitations(MembershipInvitationService service) {
        this.membershipInvitationService = service;
    }

    @GetMapping
    public ResponseEntity<Collection<UserMembershipInvitationDTO>> getMyInvitations(
        @RequestParam(name = "page", defaultValue = "0") int page, 
        @RequestParam(name = "pageSize", defaultValue = "10") int pageSize){
        CrmUserDetails userDetails = (CrmUserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Collection<UserMembershipInvitationDTO> results = this.membershipInvitationService.getUserActiveInvitations(userDetails,page, pageSize);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/{invitationId}/accept")
    public ResponseEntity<UserMembershipInvitationDTO> acceptInvitation(@PathVariable("invitationId") String invitationId){
        CrmUserDetails userDetails = (CrmUserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        this.membershipInvitationService.acceptInivationByInvitee(userDetails, invitationId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/{invitationId}/reject")
    public ResponseEntity<Void> rejectInvitation(@PathVariable("invitationId") String invitationId){
        CrmUserDetails userDetails = (CrmUserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        this.membershipInvitationService.rejectInvitationByUser(invitationId, userDetails);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }



}
