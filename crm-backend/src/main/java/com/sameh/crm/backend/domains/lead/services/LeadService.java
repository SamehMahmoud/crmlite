package com.sameh.crm.backend.domains.lead.services;

import com.sameh.crm.backend.domains.lead.entities.Lead;
import com.sameh.crm.backend.domains.lead.entities.LeadContactPoint;
import com.sameh.crm.backend.domains.lead.dto.LeadRequest;
import com.sameh.crm.backend.domains.lead.events.LeadCreatedEvent;
import com.sameh.crm.backend.domains.lead.events.LeadRemovedEvent;
import com.sameh.crm.backend.domains.lead.events.LeadUpdatedEvent;
import com.sameh.crm.backend.domains.lead.repos.LeadRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
        validateContactInfo(leadRequest.getContactInfo());
        Lead lead = new Lead();
        lead.setName(leadRequest.getName());
        lead.setOrgId(organizationId);
        lead.setJobTitle(leadRequest.getJobTitle());
        lead.setSourceType(leadRequest.getSourceType());
        lead.setContactInfo(leadRequest.getContactInfo());
        Lead savedLead = leadRepository.save(lead);
        eventPublisher.publishEvent(new LeadCreatedEvent(this, savedLead));
        return savedLead;
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p2)")
    public Lead update(String leadId, LeadRequest update, String organizationId) {
        validateContactInfo(update.getContactInfo());
        Lead lead = findLead(leadId);
        lead.setName(update.getName());
        lead.setOrgId(organizationId);
        lead.setJobTitle(update.getJobTitle());
        lead.setSourceType(update.getSourceType());
        if (update.getContactInfo() != null) {
            lead.setContactInfo(update.getContactInfo());
        }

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

    private Lead findLead(String leadId) {
        return leadRepository.findById(leadId)
                .orElseThrow(() -> new EntityNotFoundException("Lead not found: " + leadId));
    }

    private void validateContactInfo(List<LeadContactPoint> contactInfo) {
        if (contactInfo == null) {
            return;
        }

        Set<ContactKey> seen = new HashSet<>();
        for (LeadContactPoint contactPoint : contactInfo) {
            if (contactPoint == null) {
                continue;
            }

            ContactKey key = new ContactKey(
                    normalize(contactPoint.getType()),
                    normalize(contactPoint.getNormalizedValue())
            );
            if (!seen.add(key)) {
                throw new IllegalArgumentException("Duplicate lead contact info: " + contactPoint.getNormalizedValue());
            }
        }
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private record ContactKey(String type, String normalizedValue) {
    }
}
