package com.crmlite.api.organization.controllers;

import java.util.Collection;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crmlite.common.Constant;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.organization.dto.MembershipInvitationRequest;
import com.crmlite.api.organization.dto.OrgMembershipInvitationDTO;
import com.crmlite.api.organization.dto.OrganizationDTO;
import com.crmlite.api.organization.dto.OrganizationMember;
import com.crmlite.api.organization.dto.OrganizationRequest;
import com.crmlite.api.organization.services.MembershipInvitationService;
import com.crmlite.api.organization.services.OrganizationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(Constant.API_PATH + "/organizations")
public class Org {

    private final OrganizationService organizationService;
    private final MembershipInvitationService invitationService;

    public Org(OrganizationService organizationService, MembershipInvitationService invitationService) {
        this.organizationService = organizationService;
        this.invitationService = invitationService;
    }

    @GetMapping
    public ResponseEntity<List<OrganizationDTO>> getOrganizationsForCurrentUser(@AuthenticationPrincipal CrmUserDetails userDetails) {
        List<OrganizationDTO> organizations = organizationService.getOrganizationsForUser(userDetails);
        return ResponseEntity.ok(organizations);
    }

    @PostMapping
    public ResponseEntity<OrganizationDTO> createOrganization(
            @AuthenticationPrincipal CrmUserDetails userDetails,
            @Valid @RequestBody OrganizationRequest request) {
        OrganizationDTO response = organizationService.createOrganization(request, userDetails);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{organizationId}")
    @PreAuthorize("@organizationAuthorization.isOwner(#p1)")
    public ResponseEntity<OrganizationDTO> updateOrganization(
            @AuthenticationPrincipal CrmUserDetails userDetails,
            @PathVariable String organizationId,
            @Valid @RequestBody OrganizationRequest request
    ) {
        OrganizationDTO response = organizationService.updateOrganization(organizationId, request, userDetails);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{organizationId}/enable")
    @PreAuthorize("@organizationAuthorization.isOwner(#p1)")
    public ResponseEntity<OrganizationDTO> enableOrganization(
        @AuthenticationPrincipal CrmUserDetails userDetails,
        @PathVariable String organizationId) {

        return ResponseEntity.ok(organizationService.enableOrganization(organizationId, userDetails));
    }

    @PutMapping("/{organizationId}/disable")
    @PreAuthorize("@organizationAuthorization.isOwner(#p1)")
    public ResponseEntity<OrganizationDTO> disableOrganization(
        @AuthenticationPrincipal CrmUserDetails userDetails,
        @PathVariable String organizationId) {

        return ResponseEntity.ok(organizationService.disableOrganization(organizationId, userDetails));
    }

    @PostMapping("/{organizationId}/invitations")
    @PreAuthorize("@organizationAuthorization.isAdmin(#p2)")
    public ResponseEntity<OrgMembershipInvitationDTO> invite(
        @AuthenticationPrincipal CrmUserDetails userDetails,
        @Valid @RequestBody MembershipInvitationRequest request,
        @PathVariable("organizationId") String organizationId){
        
        OrgMembershipInvitationDTO response = this.invitationService.inviteUser(userDetails, organizationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/{organizationId}/invitations")
    @PreAuthorize("@organizationAuthorization.isAdmin(#p1)")
    public ResponseEntity<Collection<OrgMembershipInvitationDTO>> getOrgInvitations(
        @AuthenticationPrincipal CrmUserDetails userDetails, 
        @PathVariable("organizationId") String orgId,
        @RequestParam(name="page", defaultValue = "0") int page,
        @RequestParam(name="pageSize", defaultValue = "10") int pageSize){

        return ResponseEntity.ok(this.invitationService.getOrganizationInvitations(orgId, page, pageSize));

    }

    @PostMapping("/{organizationId}/invitations/{invitationId}/revoke")
    @PreAuthorize("@organizationAuthorization.isAdmin(#p1)")
    public ResponseEntity<Void> revokeInvitation(
        @AuthenticationPrincipal CrmUserDetails userDetails,
        @PathVariable("organizationId") String organizationId,
        @PathVariable("invitationId") String invitationId){

        this.invitationService.revokeInvitation(organizationId, invitationId, userDetails);
        return ResponseEntity.status(HttpStatusCode.valueOf(204)).build();
    }

    @DeleteMapping("/{organizationId}/members/{memberId}")
    @PreAuthorize("@organizationAuthorization.isAdmin(#p1)")
    public ResponseEntity<?> removeMembership(
        @AuthenticationPrincipal CrmUserDetails userDetails,
        @PathVariable("organizationId") String organizationId,
        @PathVariable("memberId") String memberUserId){

        this.organizationService.removeMember(organizationId, memberUserId);
        return ResponseEntity.status(HttpStatusCode.valueOf(204)).build();
    }

    @GetMapping("/{organizationId}/members")
    @PreAuthorize("@organizationAuthorization.isMember(#p1)")
    public ResponseEntity<Collection<OrganizationMember>> getMemebers(
        @AuthenticationPrincipal CrmUserDetails userDetails,
        @PathVariable("organizationId") String organizationId,
        @RequestParam(name="page",defaultValue = "0") int page,
        @RequestParam (name="pageSize", defaultValue = "10") int pageSize){
        
        
        Collection<OrganizationMember> members = this.organizationService.getOrganizationMembers(organizationId, page, pageSize);
        
        return ResponseEntity.ok(members);
    }

}

