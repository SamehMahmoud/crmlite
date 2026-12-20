package com.crmlite.api.lead.services;

import jakarta.persistence.EntityNotFoundException;
import com.crmlite.api.organization.entities.UserOrg.UserRole;
import com.crmlite.api.organization.repos.UserOrgRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.crmlite.common.CRUD;
import com.crmlite.api.audit.event.CrudEvent;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.lead.dto.LeadDTO;
import com.crmlite.api.lead.dto.LeadPreviewDTO;
import com.crmlite.api.lead.dto.LeadRequest;
import com.crmlite.api.lead.dto.LeadStatusHistoryDTO;
import com.crmlite.api.lead.dto.LeadStatusSummary;
import com.crmlite.api.lead.entities.Lead;
import com.crmlite.api.lead.entities.LeadStatus;
import com.crmlite.api.lead.entities.LeadStatusHistory;
import com.crmlite.api.lead.entities.LeadSource;
import com.crmlite.api.lead.repos.LeadRepository;
import com.crmlite.api.lead.repos.LeadStatusHistoryRepository;
import com.crmlite.api.lead.repos.LeadSourceRepository;
import com.crmlite.api.lead.events.LeadStatusChangedEvent;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

@Service
public class LeadService {


    public static String SOURCE_TYPE = "LEAD";

    private final LeadRepository leadRepository;
    private final LeadSourceRepository leadSourceRepository;
    private final LeadStatusHistoryRepository leadStatusHistoryRepository;
    private final UserOrgRepository userOrgRepository;
    private final ApplicationEventPublisher eventPublisher;

    public LeadService(
            LeadRepository leadRepository,
            LeadSourceRepository leadSourceRepository,
            LeadStatusHistoryRepository leadStatusHistoryRepository,
            UserOrgRepository userOrgRepository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.leadRepository = leadRepository;
        this.leadSourceRepository = leadSourceRepository;
        this.leadStatusHistoryRepository = leadStatusHistoryRepository;
        this.userOrgRepository = userOrgRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public LeadDTO createByUser(LeadRequest leadRequest, String organizationId, CrmUserDetails userDetails) {

        if(userDetails == null)
            throw new IllegalArgumentException("User can't be null");

        LeadSource source = getSource(userDetails.getId(), organizationId, userDetails.getUsername(), "MANUAL_ENTRY");

        LeadDTO leadDTO = createByLeadSource(leadRequest, organizationId, source, userDetails);

        eventPublisher.publishEvent(new CrudEvent(this, userDetails, CRUD.CREATE, SOURCE_TYPE));
        
        return leadDTO;
    }


    private LeadSource getSource(String id, String orgId, String nameIfAbsent, String typeIfAbsent){
        LeadSource leadSource = this.leadSourceRepository.findByIdAndOrgId(id, orgId)
            .orElseGet(()-> {
                LeadSource source = new LeadSource();
                source.setId(id);
                source.setOrgId(orgId);
                source.setName(nameIfAbsent);
                source.setType(typeIfAbsent);
                source.setCreatedAt(Instant.now());
                return LeadService.this.leadSourceRepository.save(source);
            });
        return leadSource;
    }

    protected LeadDTO createByLeadSource(
        LeadRequest leadRequest,
        String organizationId, 
        LeadSource source, 
        CrmUserDetails createdBy){
        Lead lead = new Lead();
        lead.setName(leadRequest.getName());
        lead.setOrgId(organizationId);
        lead.setCreatedBy(createdBy == null ? null : createdBy.getId());
        lead.setJobTitle(leadRequest.getJobTitle());
        lead.setPhone(leadRequest.getPhone());
        lead.setEmail(leadRequest.getEmail());
        lead.setWebsite(leadRequest.getWebsite());
        lead.setCompanyName(leadRequest.getCompanyName());
        lead.setBudget(leadRequest.getBudget());
        lead.setExtraFields(leadRequest.getExtraAttributes().isEmpty() ? null : leadRequest.getExtraAttributes());
        lead.setLeadSource(source);
        Lead saved = this.leadRepository.save(lead);
        leadStatusHistoryRepository.save(new LeadStatusHistory(
                saved,
                null,
                saved.getStatus(),
                createdBy == null ? null : createdBy.getId(),
                saved.getCreatedAt()));
        return LeadDTO.fromEntity(lead, source, createdBy);
    }

    @Transactional
    public LeadDTO createBySourceId(LeadRequest leadRequest, String organizationId, String sourceId){
        LeadSource source = this.leadSourceRepository.findByIdAndOrgId(sourceId, organizationId).orElseThrow(()-> new EntityNotFoundException("Invalid lead source"));
        return createByLeadSource(leadRequest, organizationId, source, null);
    }


    @Transactional(readOnly = true)
    public Page<LeadPreviewDTO> getLeads(
            String organizationId, Pageable pageable, boolean myLeads, CrmUserDetails userDetails) {
        UserRole role = requireOrganizationRole(organizationId, userDetails);
        if (role == UserRole.MEMBER || myLeads) {
            return leadRepository.findAssignedLeadPreviewsByOrgId(organizationId, userDetails.getId(), pageable);
        }
        return leadRepository.findLeadPreviewsByOrgId(organizationId, pageable);
    }

    @Transactional(readOnly = true)
    public LeadDTO getLead(String leadId, String organizationId, CrmUserDetails userDetails) {
        UserRole role = requireOrganizationRole(organizationId, userDetails);
        LeadDTO lead = findLeadDTO(leadId, organizationId);
        ensureLeadIsVisible(lead.assigneeUserId(), role, userDetails);
        return lead;
    }

    @Transactional
    public LeadDTO update(String leadId, LeadRequest update, String organizationId, CrmUserDetails userDetails) {
        UserRole role = requireOrganizationRole(organizationId, userDetails);
        Lead lead = findLead(leadId, organizationId);
        ensureLeadIsVisible(lead.getAssigneeUserId(), role, userDetails);
        lead.setName(update.getName());
        lead.setOrgId(organizationId);
        lead.setJobTitle(update.getJobTitle());
        lead.setPhone(update.getPhone());
        lead.setEmail(update.getEmail());
        lead.setWebsite(update.getWebsite());
        lead.setCompanyName(update.getCompanyName());
        lead.setBudget(update.getBudget());
        lead.setExtraFields(update.getExtraAttributes().isEmpty() ? null : update.getExtraAttributes());
        Lead savedLead = leadRepository.save(lead);
        eventPublisher.publishEvent(new CrudEvent(this, userDetails, CRUD.UPDATE, SOURCE_TYPE));
        return findLeadDTO(savedLead.getId(), organizationId);
    }

    @Transactional
    public LeadStatusHistoryDTO changeStatus(
            String leadId, String organizationId, LeadStatus newStatus, CrmUserDetails actor) {
        UserRole role = requireOrganizationRole(organizationId, actor);
        Lead lead = leadRepository.findByIdAndOrgIdForUpdate(leadId, organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Lead not found: " + leadId));
        ensureLeadIsVisible(lead.getAssigneeUserId(), role, actor);

        if (newStatus == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Lead status is required");
        }

        LeadStatus oldStatus = lead.getStatus();
        if (oldStatus == newStatus) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Lead is already in status " + newStatus);
        }
        if (newStatus == LeadStatus.CONVERTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Lead status cannot be set to CONVERTED directly");
        }

        Instant changedAt = Instant.now();
        lead.setStatus(newStatus);
        leadRepository.save(lead);

        LeadStatusHistory history = leadStatusHistoryRepository.save(
                new LeadStatusHistory(lead, oldStatus, newStatus, actor.getId(), changedAt));

        eventPublisher.publishEvent(new LeadStatusChangedEvent(
                this, lead.getId(), organizationId, oldStatus, newStatus, actor, changedAt));

        return new LeadStatusHistoryDTO(
                history.getId(), lead.getId(), oldStatus, newStatus, actor.getUsername(), history.getChangedAt());
    }

    @Transactional(readOnly = true)
    public Page<LeadStatusHistoryDTO> getStatusHistory(
            String leadId, String organizationId, int page, int pageSize, CrmUserDetails userDetails) {
        UserRole role = requireOrganizationRole(organizationId, userDetails);
        Lead lead = findLead(leadId, organizationId);
        ensureLeadIsVisible(lead.getAssigneeUserId(), role, userDetails);

        Pageable pageable = PageRequest.of(page, pageSize,
                Sort.by(Sort.Order.desc("changedAt"), Sort.Order.desc("id")));
        return leadStatusHistoryRepository.findLeadStatusHistories(leadId, organizationId, pageable);
    }

    @Transactional
    public void remove(String leadId, String organizationId, CrmUserDetails user) {
        int deletedCount = leadRepository.deleteByLeadIdAndOrganizationId(leadId, organizationId);
        if (deletedCount == 0) {
            throw new EntityNotFoundException("Lead not found: " + leadId);
        }
        eventPublisher.publishEvent(new CrudEvent(this, user,CRUD.DELETE, SOURCE_TYPE));
    }

    private Lead findLead(String leadId, String organizationId) {
        return leadRepository.findByIdAndOrgId(leadId, organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Lead not found: " + leadId));
    }

    private LeadDTO findLeadDTO(String leadId, String organizationId) {
        return leadRepository.findLeadDTOByIdAndOrgId(leadId, organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Lead not found: " + leadId));
    }


    @Transactional(readOnly = true)
    public Collection<LeadStatusSummary> getSummries(String organizationId, CrmUserDetails userDetails){
        UserRole role = requireOrganizationRole(organizationId, userDetails);
        if (role == UserRole.MEMBER) {
            return this.leadRepository.getStatusSummariesByOrgIdAndAssigneeUserId(
                    organizationId, userDetails.getId());
        }
        List<LeadStatusSummary> statusSummaries = this.leadRepository.getStatusSummaries(organizationId);
        return statusSummaries;
    }

    private UserRole requireOrganizationRole(String organizationId, CrmUserDetails userDetails) {
        if (userDetails == null || userDetails.getId() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Organization access denied");
        }
        return userOrgRepository.findRole(organizationId, userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Organization access denied"));
    }

    private void ensureLeadIsVisible(String assigneeUserId, UserRole role, CrmUserDetails userDetails) {
        if (role == UserRole.MEMBER && !userDetails.getId().equals(assigneeUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Lead access denied");
        }
    }


}
