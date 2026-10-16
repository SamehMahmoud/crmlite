package com.sameh.crm.backend.domains.organization.services;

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
import org.springframework.transaction.annotation.Transactional;
import com.sameh.crm.backend.domains.auth.entities.User;
import com.sameh.crm.backend.domains.auth.repos.UserRepository;
import com.sameh.crm.backend.domains.auth.services.CrmUserDetails;
import com.sameh.crm.backend.domains.organization.dto.MembershipInvitationRequest;
import com.sameh.crm.backend.domains.organization.dto.InvitationAcceptanceResponse;
import com.sameh.crm.backend.domains.organization.dto.MembershipInvitationDTO;
import com.sameh.crm.backend.domains.organization.entities.MembershipInvitation;
import com.sameh.crm.backend.domains.organization.entities.Organization;
import com.sameh.crm.backend.domains.organization.entities.UserOrg;
import com.sameh.crm.backend.domains.organization.entities.UserOrg.UserRole;
import com.sameh.crm.backend.domains.organization.entities.UserOrgCompositeId;
import com.sameh.crm.backend.domains.organization.events.MembershipInvitationAcceptanceEvent;
import com.sameh.crm.backend.domains.organization.events.MembershipInvitationEvent;
import com.sameh.crm.backend.domains.organization.repos.MembershipInvitationRepo;
import com.sameh.crm.backend.domains.organization.repos.OrganizationRepository;
import com.sameh.crm.backend.domains.organization.repos.UserOrgRepository;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;

public class MembershipInvitationService {

    @Value(value = "${invitation.expiry.days}")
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


    @Transactional(label = "membership_invitation_creation")
    public MembershipInvitationDTO inviteUserByEamil(CrmUserDetails invitor, String organizationId, MembershipInvitationRequest request ){
        String email = request.getInviteeEmail();
        Organization organization = findOrganization(organizationId);
        Optional<User> inviteeUserOpt = this.userRepository.findByEmail(email);
        String inviteeUserId = null;
        if(inviteeUserOpt.isPresent()){
            User inviteeUser = inviteeUserOpt.get();
            inviteeUserId = inviteeUser.getId();
            UserOrg userOrg = findMemebership(organizationId, inviteeUserId);
            if(userOrg != null){
                throw new EntityExistsException("User : " + inviteeUser.getUsername() + " already exists in the organization " + organization.getName());
            }
        }
        Instant currentInstant = Instant.now();
        Instant expiryInstant = currentInstant.plus(invitationExpiryInDays, ChronoUnit.DAYS);
        UserOrg.UserRole role = UserRole.valueOf(request.getIntendedRole());
        String id = UUID.randomUUID().toString();
        MembershipInvitation membershipInvitation = new MembershipInvitation();
        membershipInvitation.setId(id);
        membershipInvitation.setInviteeUserId(inviteeUserId);
        membershipInvitation.setOrgId(organizationId);
        membershipInvitation.setCreatedAt(currentInstant);
        membershipInvitation.setExpiresAt(expiryInstant);
        membershipInvitation.setIntendedRole(role);
        membershipInvitation.setInviteeEmail(email);
        membershipInvitation.setCreatedBy(invitor.getId());
        MembershipInvitation savedMembershipInvitation = this.membershipInvitationRepo.save(membershipInvitation);
        
        this.eventPublisher.publishEvent(new MembershipInvitationEvent(this, savedMembershipInvitation));

        MembershipInvitationDTO response = new MembershipInvitationDTO(id, email, expiryInstant);
        return response;
    }


    private UserOrg findMemebership(String organizationId, String userId) {
        UserOrgCompositeId searchCompositeId = new UserOrgCompositeId();
        searchCompositeId.setOrgId(organizationId);
        searchCompositeId.setUserId(userId);
        UserOrg userOrg = this.userOrgRepository.getReferenceById(searchCompositeId);
        return userOrg;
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
    public Collection<MembershipInvitationDTO> getUserActiveInvitations(String userId, int page, int pageSize){
        Pageable pageable = PageRequest.of(page, pageSize);
        Collection<MembershipInvitation> result = this.membershipInvitationRepo.findUserActiveInvitations(userId, pageable);
        return result.stream().map(original -> new MembershipInvitationDTO(original.getId(), original.getInviteeUserId(), original.getExpiresAt())).toList();
    }

    /**
     * For owner or admin
     * @param organizationId
     * @param page
     * @param pageSize
     * @return
     */
    public Collection<MembershipInvitationDTO> getOrganizationInvitations(String organizationId, int page, int pageSize){
        Pageable pageable = PageRequest.of(page, pageSize);
        Collection<MembershipInvitation> result = this.membershipInvitationRepo.findByOrgId(organizationId, pageable);
        return result.stream().map(original -> new MembershipInvitationDTO(original.getId(), original.getInviteeUserId(), original.getExpiresAt())).toList();
    }

    @Transactional
    public InvitationAcceptanceResponse acceptInivationByInvitee(CrmUserDetails user, String invitationId){

        String inviteeUserId = user.getId();

        Optional<MembershipInvitation> invitationOptional = this.membershipInvitationRepo.findActiveInviteeInvitation(invitationId,inviteeUserId);

        MembershipInvitation invitation = invitationOptional.orElseThrow(()->new EntityNotFoundException("Invitation not found !"));

        Instant acceptanceTimeInstant = Instant.now();

        int updateCount = this.membershipInvitationRepo.acceptInvitationByInvitee(user.getId(), invitationId, acceptanceTimeInstant);

        if(updateCount == 0)
            throw new EntityNotFoundException("Invalid or missing Invitation");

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

        InvitationAcceptanceResponse response = new InvitationAcceptanceResponse(invitation.getId(), invitation.getOrgId(), invitation.getIntendedRole().name(), "SUCCESS");

        this.eventPublisher.publishEvent(new MembershipInvitationAcceptanceEvent(this, response));
    
        return response;
    }



}
