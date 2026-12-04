package com.crmlite.api.lead.services;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crmlite.common.CRUD;
import com.crmlite.api.audit.event.CrudEvent;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.lead.dto.LeadDTO;
import com.crmlite.api.lead.dto.LeadPreviewDTO;
import com.crmlite.api.lead.dto.LeadRequest;
import com.crmlite.api.lead.dto.LeadStatusSummary;
import com.crmlite.api.lead.entities.Lead;
import com.crmlite.api.lead.entities.LeadSource;
import com.crmlite.api.lead.entities.LeadSourceType;
import com.crmlite.api.lead.repos.LeadRepository;
import com.crmlite.api.lead.repos.LeadSourceRepository;
import java.util.Collection;
import java.util.List;

@Service
public class LeadService {


    public static String SOURCE_TYPE = "LEAD";

    private final LeadRepository leadRepository;
    private final LeadSourceRepository leadSourceRepository;
    private final ApplicationEventPublisher eventPublisher;

    public LeadService(
            LeadRepository leadRepository,
            LeadSourceRepository leadSourceRepository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.leadRepository = leadRepository;
        this.leadSourceRepository = leadSourceRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p1)")
    public LeadDTO create(LeadRequest leadRequest, String organizationId, CrmUserDetails userDetails) {
        Lead lead = new Lead();
        lead.setName(leadRequest.getName());
        lead.setOrgId(organizationId);
        lead.setCreatedBy(userDetails == null ? null : userDetails.getId());
        lead.setJobTitle(leadRequest.getJobTitle());
        lead.setPhone(leadRequest.getPhone());
        lead.setEmail(leadRequest.getEmail());
        lead.setWebsite(leadRequest.getWebsite());
        lead.setCompanyName(leadRequest.getCompanyName());
        lead.setBudget(leadRequest.getBudget());
        lead.setExtraFields(leadRequest.getExtraAttributes().isEmpty() ? null : leadRequest.getExtraAttributes());
        LeadSource leadSource = new LeadSource();
        leadSource.setName("Manual entry");
        leadSource.setType(LeadSourceType.MANUAL.name());
        lead.setLeadSource(leadSourceRepository.save(leadSource));

        Lead savedLead = leadRepository.save(lead);
        eventPublisher.publishEvent(new CrudEvent(this, userDetails, CRUD.CREATE, SOURCE_TYPE));
        return findLeadDTO(savedLead.getId(), organizationId);
    }


    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public Page<LeadPreviewDTO> getLeads(String organizationId, Pageable pageable, boolean myLeads, String userId) {
        if (myLeads) {
            if (userId == null) {
                return Page.empty(pageable);
            }
            return leadRepository.findAssignedLeadPreviewsByOrgId(organizationId, userId, pageable);
        }
        return leadRepository.findLeadPreviewsByOrgId(organizationId, pageable);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p1)")
    public LeadDTO getLead(String leadId, String organizationId) {
        return findLeadDTO(leadId, organizationId);
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p2)")
    public LeadDTO update(String leadId, LeadRequest update, String organizationId, CrmUserDetails userDetails) {
        Lead lead = findLead(leadId, organizationId);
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
    @PreAuthorize("@organizationAuthorization.isAdmin(#p1)")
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
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public Collection<LeadStatusSummary> getSummries(String organizationId){
        List<LeadStatusSummary> statusSummaries = this.leadRepository.getStatusSummaries(organizationId);
        return statusSummaries;
    }


}
