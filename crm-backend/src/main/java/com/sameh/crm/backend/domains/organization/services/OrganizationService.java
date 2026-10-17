package com.sameh.crm.backend.domains.organization.services;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sameh.crm.backend.domains.auth.dto.UserRecord;
import com.sameh.crm.backend.domains.auth.entities.User;
import com.sameh.crm.backend.domains.auth.repos.UserRepository;
import com.sameh.crm.backend.domains.auth.services.CrmUserDetails;
import com.sameh.crm.backend.domains.organization.dto.OrganizationDTO;
import com.sameh.crm.backend.domains.organization.dto.OrganizationRequest;
import com.sameh.crm.backend.domains.organization.entities.Organization;
import com.sameh.crm.backend.domains.organization.entities.Organization.OrgStatus;
import com.sameh.crm.backend.domains.organization.entities.UserOrg;
import com.sameh.crm.backend.domains.organization.repos.MembershipInvitationRepo;
import com.sameh.crm.backend.domains.organization.repos.OrganizationRepository;
import com.sameh.crm.backend.domains.organization.repos.UserOrgRepository;
import com.sameh.crm.backend.domains.organization.utilz.InvitationTokenizer;

import jakarta.persistence.EntityNotFoundException;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final UserOrgRepository userOrgRepository;
    



    @Autowired
    private InvitationTokenizer tokenizer;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    public OrganizationService(
            OrganizationRepository organizationRepository,
            UserRepository userRepository,
            UserOrgRepository userOrgRepository
    ) {
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.userOrgRepository = userOrgRepository;
    }

    @Transactional
    public OrganizationDTO createOrganization(OrganizationRequest request, CrmUserDetails userDetails) {
        Organization organization = new Organization(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getBusinessCategory(),
                request.getWebsite(),
                request.getAddress(),
                request.getCountry(),
                userDetails.getId()
        );

        Organization savedOrganization = organizationRepository.save(organization);
        User user = userRepository.getReferenceById(userDetails.getId());
        UserOrg ownerMembership = new UserOrg(
                user,
                savedOrganization,
                UserOrg.UserRole.OWNER,
                userDetails.getId(),
                Instant.now()
        );
        userOrgRepository.save(ownerMembership);

        return new OrganizationDTO(savedOrganization);
    }

    @Transactional
    public OrganizationDTO updateOrganization(String organizationId, OrganizationRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Organization not found: " + organizationId
                ));

        organization.setName(request.getName());
        organization.setEmail(request.getEmail());
        organization.setPhone(request.getPhone());
        organization.setBusinessCategory(request.getBusinessCategory());
        organization.setWebsite(request.getWebsite());
        organization.setAddress(request.getAddress());
        organization.setCountry(request.getCountry());

        return new OrganizationDTO(organizationRepository.saveAndFlush(organization));
    }

    @Transactional
    public OrganizationDTO enableOrganization(String organizationId) {
        Organization organization = findOrganization(organizationId);
        organization.setStatus(OrgStatus.ACTIVE);
        return new OrganizationDTO(organizationRepository.saveAndFlush(organization));
    }

    @Transactional
    public OrganizationDTO disableOrganization(String organizationId) {
        Organization organization = findOrganization(organizationId);
        organization.setStatus(OrgStatus.INACTIVE);
        return new OrganizationDTO(organizationRepository.saveAndFlush(organization));
    }

    @Transactional(readOnly = true)
    public List<OrganizationDTO> getOrganizationsForUser(CrmUserDetails userDetails) {
        return userOrgRepository.findAllByUser_Id(userDetails.getId()).stream()
                .map(UserOrg::getOrganization)
                .map(OrganizationDTO::new)
                .toList();
    }

    private Organization findOrganization(String organizationId) {
        return organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Organization not found: " + organizationId
                ));
    }
/* 
    public Collection<UserRecord> getOrganizationMembers(String organizationId, int page, int pageSize){



    }
    
*/


}
