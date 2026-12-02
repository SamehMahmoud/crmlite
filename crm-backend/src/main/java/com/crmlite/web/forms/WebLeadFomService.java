package com.crmlite.web.forms;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.crmlite.api.lead.entities.Lead;
import com.crmlite.api.lead.entities.LeadForm;
import com.crmlite.api.lead.entities.LeadSourceType;
import com.crmlite.api.lead.repos.LeadFormRepository;
import com.crmlite.api.lead.repos.LeadRepository;
import com.crmlite.api.organization.entities.Organization;
import com.crmlite.api.organization.repos.OrganizationRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class WebLeadFomService {

    private final LeadFormRepository formRepository;
    private final OrganizationRepository organizationRepository;
    private final LeadRepository leadRepository;
    private final FormSubmissionFactory formSubmissionFactory;

    public WebLeadFomService(
            LeadFormRepository formRepository,
            OrganizationRepository organizationRepository,
            LeadRepository leadRepository,
            FormSubmissionFactory formSubmissionFactory
    ) {
        this.formRepository = formRepository;
        this.organizationRepository = organizationRepository;
        this.leadRepository = leadRepository;
        this.formSubmissionFactory = formSubmissionFactory;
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
        LeadFormSubmission submission = formSubmissionFactory.create(form, submittedValues);

        Lead lead = new Lead();
        lead.setOrgId(form.getOrgId());
        lead.setLeadFormId(form.getId());
        lead.setSourceType(LeadSourceType.WEBSITE);
        assignLeadFields(lead, submission);
        lead.setExtraFields(submission.getExtraFields().isEmpty() ? null : submission.getExtraFields());
        return leadRepository.save(lead);
    }

    private void assignLeadFields(Lead lead, LeadFormSubmission submission) {
        lead.setName(submission.getName());
        lead.setEmail(submission.getEmail());
        lead.setPhone(submission.getPhone());
        lead.setCompanyName(submission.getCompanyName());
        lead.setJobTitle(submission.getJobTitle());
        lead.setWebsite(submission.getWebsite());
        if (submission.getBudget() != null) {
            lead.setBudget(new BigDecimal(submission.getBudget()));
        }
    }
}
