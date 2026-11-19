package com.crmlite.domains.organization.services;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crmlite.domains.auth.entities.User;
import com.crmlite.domains.auth.repos.UserRepository;
import com.crmlite.domains.auth.services.CrmUserDetails;
import com.crmlite.domains.organization.dto.MembershipInvitationRequest;
import com.crmlite.domains.organization.dto.OrgMembershipInvitationDTO;
import com.crmlite.domains.organization.dto.UserMembershipInvitationDTO;
import com.crmlite.domains.organization.dto.MembershipInvitationRequest.InviteeRefernceType;
import com.crmlite.domains.organization.entities.MembershipInvitation;
import com.crmlite.domains.organization.entities.Organization;
import com.crmlite.domains.organization.entities.UserOrg;
import com.crmlite.domains.organization.entities.UserOrgCompositeId;
import com.crmlite.domains.organization.entities.MembershipInvitation.InvitationStatus;
import com.crmlite.domains.organization.entities.UserOrg.UserRole;
import com.crmlite.domains.organization.events.MembershipInvitationEvent;
import com.crmlite.domains.organization.repos.MembershipInvitationRepo;
import com.crmlite.domains.organization.repos.OrganizationRepository;
import com.crmlite.domains.organization.repos.UserOrgRepository;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;


@Service
public class MembershipInvitationService {

    @Value(value = "${org.membership.invitation.expiry.days}")
    private long invitationExpiryInDays = 3;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    private final MembershipInvitationRepo membershipInvitationRepo;
    private final UserOrgRepository userOrgRepository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;

    @Autowired
    public MembershipInvitationService(MembershipInvitationRepo membershipInvitationRepo,UserRepository userRepository,
            UserOrgRepository userOrgRepository, OrganizationRepository organizationRepository) {
        this.membershipInvitationRepo = membershipInvitationRepo;
        this.userOrgRepository = userOrgRepository;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
    }

    @PreAuthorize("@organizationAuthorization.isAdmin(#p1)")
    @Transactional(label = "membership_invitation_creation")
    public OrgMembershipInvitationDTO inviteUser(CrmUserDetails invitor, String organizationId, MembershipInvitationRequest request){
        
        Organization organization = findOrganization(organizationId);
        UserOrg.UserRole role = UserRole.valueOf(request.getIntendedRole().toUpperCase());
        String inviteeReference = request.getInviteeReference();
        MembershipInvitationRequest.InviteeRefernceType refernceType = request.getInviteeReferenceType();

        User inviteeUser = null;
        String email = null;
        String inviteeUserId = null;

        // Invite User by email
        if(refernceType == InviteeRefernceType.EMAIL){
            email = inviteeReference;
            inviteeUser = this.userRepository.findByEmail(email).orElseGet(()->null);
        }else{// or invite existing User
            inviteeUserId = inviteeReference;
            inviteeUser = this.userRepository.findById(inviteeUserId).orElseThrow(()->new EntityNotFoundException("Invalid user Id :" + inviteeReference));
            email = inviteeUser.getEmail();
        }

        // Check if the use exists and already joined the Organization before
        if(inviteeUser != null){
            UserOrg userOrg = findMemebership(organizationId, inviteeUser.getId());
            if(userOrg != null){
                throw new EntityExistsException("User : " + inviteeUser.getUsername() + " already exists in the organization " + organization.getName());
            }            
        }

        int validInvitationCount = this.membershipInvitationRepo.getValidInvitationsCount(email, organizationId);

        if(validInvitationCount > 0)
            throw new EntityExistsException("Invitee already has an invitation for this organization");

        MembershipInvitation membershipInvitation = createMembershipInvitation(invitor, organizationId, email,inviteeUserId, role);
        MembershipInvitation savedMembershipInvitation = this.membershipInvitationRepo.save(membershipInvitation);
        
        // Publish the event to send mail
        this.eventPublisher.publishEvent(new MembershipInvitationEvent(this, savedMembershipInvitation, invitor));

        OrgMembershipInvitationDTO response = OrgMembershipInvitationDTO.fromEntity(savedMembershipInvitation, inviteeUser, invitor);
        return response;
    }


    
    private MembershipInvitation createMembershipInvitation(CrmUserDetails invitor, String organizationId, String email, String inviteeUserId, UserOrg.UserRole role) {
        String id = UUID.randomUUID().toString();
        Instant currentInstant = Instant.now();
        Instant expiryInstant = currentInstant.plus(invitationExpiryInDays, ChronoUnit.DAYS);
        MembershipInvitation membershipInvitation = new MembershipInvitation();
        membershipInvitation.setId(id);
        membershipInvitation.setInviteeUserId(inviteeUserId);
        membershipInvitation.setOrgId(organizationId);
        membershipInvitation.setCreatedAt(currentInstant);
        membershipInvitation.setExpiresAt(expiryInstant);
        membershipInvitation.setIntendedRole(role);
        membershipInvitation.setInviteeEmail(email.toLowerCase());
        membershipInvitation.setCreatedBy(invitor.getId());
        return membershipInvitation;
    }


    private UserOrg findMemebership(String organizationId, String userId) {
        UserOrgCompositeId searchCompositeId = new UserOrgCompositeId();
        searchCompositeId.setOrgId(organizationId);
        searchCompositeId.setUserId(userId);
        Optional<UserOrg> membershipOpt = this.userOrgRepository.findById(searchCompositeId);
        return membershipOpt.orElseGet(()-> null);
    }
    
    
    private Organization findOrganization(String organizationId) {
        return organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Organization not found: " + organizationId
                ));
    }

    /**
     * For regular member
     * @param userId
     * @param page
     * @param pageSize
     * @return
     */
    public Collection<UserMembershipInvitationDTO> getUserActiveInvitations(CrmUserDetails userDetails, int page, int pageSize){
        Pageable pageable = PageRequest.of(page, pageSize);
        Collection<UserMembershipInvitationDTO> result = this.membershipInvitationRepo.findUserActiveInvitations(userDetails.getId(), userDetails.getEmail(), pageable);
        //return result.stream().map(original -> MembershipInvitationDTO.fromEntity(original, findOrganization(original.getOrgId()))).toList();
        return result;
    }

    /**
     * For owner or admin
     * @param organizationId
     * @param page
     * @param pageSize
     * @return
     */
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public Collection<OrgMembershipInvitationDTO> getOrganizationInvitations(String organizationId, int page, int pageSize){
        Pageable pageable = PageRequest.of(page, pageSize);
        Collection<OrgMembershipInvitationDTO> result = this.membershipInvitationRepo.findByOrgId(organizationId, pageable);
        //Organization organization = findOrganization(organizationId);
        return result;
    }

    @Transactional
    public void acceptInivationByInvitee(CrmUserDetails user, String invitationId){

        String inviteeUserId = user.getId();
        String inviteeEmail = user.getEmail();

        Optional<MembershipInvitation> invitationOptional = this.membershipInvitationRepo.findActiveInviteeInvitation(invitationId,inviteeEmail);

        MembershipInvitation invitation = invitationOptional.orElseThrow(()->new EntityNotFoundException("Invitation not found !"));

        if(invitation.getStatus() != InvitationStatus.PENDING)
            throw new EntityExistsException("Wrong invitation");

        Instant acceptanceTimeInstant = Instant.now();

        int updateCount = this.membershipInvitationRepo.acceptInvitationByInvitee(invitationId, user.getEmail().toLowerCase());

        if(updateCount == 0)
            throw new EntityNotFoundException("Invalid or missing Invitation");

        invitation.setStatus(InvitationStatus.ACCEPTED);

        String organizationId = invitation.getOrgId();

        Organization organization = findOrganization(organizationId);

        Optional<User> inviteeUserOpt = this.userRepository.findById(inviteeUserId);

        User inviteeUser = inviteeUserOpt.orElseThrow(() -> new EntityNotFoundException("Invitee user not found !"));

        UserOrg membership = new UserOrg();
        UserOrgCompositeId membershipId = new UserOrgCompositeId();
        membershipId.setOrgId(organization.getId());
        membershipId.setUserId(inviteeUserId);
        membership.setId(membershipId);
        membership.setOrganization(organization);
        membership.setUser(inviteeUser);
        membership.setCreatedBy(invitation.getCreatedBy());
        membership.setRole(invitation.getIntendedRole());
        membership.setCreatedAt(acceptanceTimeInstant);
        
        this.userOrgRepository.save(membership);

        //UserMembershipInvitationDTO response = UserMembershipInvitationDTO.fromEntity(invitation, organization);

        this.eventPublisher.publishEvent(new MembershipInvitationEvent(this, invitation, user));
    
        //return response;
    }


    @Transactional
    public void rejectInvitationByUser(String invitationId, CrmUserDetails user){
        
        String inviteeEmail = user.getEmail();

        Optional<MembershipInvitation> invitationOptional = this.membershipInvitationRepo.findActiveInviteeInvitation(invitationId,inviteeEmail);
        MembershipInvitation invitation = invitationOptional.orElseThrow(()->new EntityNotFoundException("Invitation not found !"));
        int updateCount = this.membershipInvitationRepo.rejectInvitationByInvitee(invitationId, inviteeEmail);
        
        if(updateCount == 0)
            throw new EntityNotFoundException("Invalid or missing Invitation");

        invitation.setStatus(InvitationStatus.REJECTED);
        this.eventPublisher.publishEvent(new MembershipInvitationEvent(this, invitation, user));
        
    }

    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    @Transactional
    public void revokeInvitation(String organizationId, String invitationId, CrmUserDetails actor){
        Optional<MembershipInvitation> invitationOptional = this.membershipInvitationRepo
                .findActiveOrganizationInvitation(invitationId, organizationId);
        MembershipInvitation invitation = invitationOptional
                .orElseThrow(() -> new EntityNotFoundException("Invitation not found !"));

        int updateCount = this.membershipInvitationRepo
                .revokeInvitationByOrganization(invitationId, organizationId);

        if(updateCount == 0)
            throw new EntityNotFoundException("Invalid or missing Invitation");

        invitation.setStatus(InvitationStatus.REVOKED);
        this.eventPublisher.publishEvent(new MembershipInvitationEvent(this, invitation, actor));
    }



}
