package com.crmlite.domains.lead.services;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.crmlite.domains.lead.dto.LeadRequest;
import com.crmlite.domains.lead.dto.LeadStatusSummary;
import com.crmlite.domains.lead.entities.Lead;
import com.crmlite.domains.lead.events.LeadCreatedEvent;
import com.crmlite.domains.lead.events.LeadRemovedEvent;
import com.crmlite.domains.lead.events.LeadUpdatedEvent;
import com.crmlite.domains.lead.repos.LeadRepository;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class LeadService {

    private final LeadRepository leadRepository;
    private final ApplicationEventPublisher eventPublisher;

    public LeadService(LeadRepository leadRepository, ApplicationEventPublisher eventPublisher) {
        this.leadRepository = leadRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p1)")
    public Lead create(LeadRequest leadRequest, String organizationId) {
        Lead lead = new Lead();
        lead.setName(leadRequest.getName());
        lead.setOrgId(organizationId);
        lead.setJobTitle(leadRequest.getJobTitle());
        lead.setPhone(leadRequest.getPhone());
        lead.setEmail(leadRequest.getEmail());
        lead.setWebsite(leadRequest.getWebsite());
        lead.setSourceType(leadRequest.getSourceType());
        Lead savedLead = leadRepository.save(lead);
        eventPublisher.publishEvent(new LeadCreatedEvent(this, savedLead));
        return savedLead;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public Page<Lead> getLeads(String organizationId, Pageable pageable) {
        return leadRepository.findAllByOrgId(organizationId, pageable);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p1)")
    public Lead getLead(String leadId, String organizationId) {
        return findLead(leadId, organizationId);
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p2)")
    public Lead update(String leadId, LeadRequest update, String organizationId) {
        Lead lead = findLead(leadId, organizationId);
        lead.setName(update.getName());
        lead.setOrgId(organizationId);
        lead.setJobTitle(update.getJobTitle());
        lead.setPhone(update.getPhone());
        lead.setEmail(update.getEmail());
        lead.setWebsite(update.getWebsite());
        lead.setSourceType(update.getSourceType());

        Lead savedLead = leadRepository.save(lead);
        eventPublisher.publishEvent(new LeadUpdatedEvent(this, savedLead));
        return savedLead;
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isAdmin(#p1)")
    public void remove(String leadId, String organizationId) {
        int deletedCount = leadRepository.deleteByLeadIdAndOrganizationId(leadId, organizationId);
        if (deletedCount == 0) {
            throw new EntityNotFoundException("Lead not found: " + leadId);
        }
        eventPublisher.publishEvent(new LeadRemovedEvent(this, leadId, organizationId));
    }

    private Lead findLead(String leadId, String organizationId) {
        return leadRepository.findByIdAndOrgId(leadId, organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Lead not found: " + leadId));
    }


    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public Collection<LeadStatusSummary> getSummries(String organizationId){
        List<LeadStatusSummary> statusSummaries = this.leadRepository.getStatusSummaries(organizationId);
        return statusSummaries;
    }


}
