package com.crmlite.web.forms;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.crmlite.api.lead.dto.LeadRequest;
import com.crmlite.api.lead.entities.Lead;
import com.crmlite.api.lead.entities.LeadForm;
import com.crmlite.api.lead.repos.LeadSourceRepository;
import com.crmlite.api.lead.repos.LeadFormRepository;
import com.crmlite.api.lead.repos.LeadRepository;
import com.crmlite.api.lead.services.LeadFormService;
import com.crmlite.api.organization.entities.Organization;
import com.crmlite.api.organization.repos.OrganizationRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class WebLeadFomService {

    private final LeadFormRepository formRepository;
    private final OrganizationRepository organizationRepository;
    private final LeadRepository leadRepository;
    private final LeadSourceRepository leadSourceRepository;
    private final FormSubmissionFactory formSubmissionFactory;

    private LeadFormService apiService;

    public WebLeadFomService(
            LeadFormRepository formRepository,
            OrganizationRepository organizationRepository,
            LeadRepository leadRepository,
            LeadSourceRepository leadSourceRepository,
            FormSubmissionFactory formSubmissionFactory,
            LeadFormService apiService
    ) {
        this.formRepository = formRepository;
        this.organizationRepository = organizationRepository;
        this.leadRepository = leadRepository;
        this.leadSourceRepository = leadSourceRepository;
        this.formSubmissionFactory = formSubmissionFactory;
        this.apiService = apiService;
    }

    public FormWrapper loadForm(String id) {
        
        LeadForm form = formRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lead form not found: " + id));

        if (form.getExpiresAt() != null && !form.getExpiresAt().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.GONE, "Lead form has expired");
        }
        if (!form.isActive()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Lead form is inactive");
        }

        Organization organization = organizationRepository.findById(form.getOrgId()).orElseThrow(()-> new IllegalAccessError("Invalid form details") );

        return new FormWrapper(form,organization);
    }

    @Transactional
    public Lead submitForm(String id, Map<String, String> submittedValues) {
        LeadForm form = loadForm(id).form();
        LeadRequest request = formSubmissionFactory.create(form, submittedValues);

        Lead lead = new Lead();
        lead.setOrgId(form.getOrgId());
        lead.setLeadSource(leadSourceRepository.getReferenceById(form.getId()));
        lead.setName(request.getName());
        lead.setEmail(request.getEmail());
        lead.setPhone(request.getPhone());
        lead.setCompanyName(request.getCompanyName());
        lead.setJobTitle(request.getJobTitle());
        lead.setWebsite(request.getWebsite());
        lead.setBudget(request.getBudget());
        lead.setExtraFields(request.getExtraAttributes().isEmpty() ? null : request.getExtraAttributes());
        return leadRepository.save(lead);
    }
}
