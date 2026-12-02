package com.crmlite.api.lead.services;

import java.time.Instant;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaBuilder.In;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.crmlite.common.CRUD;
import com.crmlite.api.audit.event.CrudEvent;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.lead.dto.LeadFormDTO;
import com.crmlite.api.lead.dto.LeadFormPreviewDTO;
import com.crmlite.api.lead.dto.LeadFormRequest;
import com.crmlite.api.lead.entities.LeadForm;
import com.crmlite.api.lead.repos.LeadFormRepository;

@Service
public class LeadFormService {

    private LeadFormRepository repository;

    @Value("${lead.form.baseURL}")
    private String formBaseURL;

    @Autowired
    private ApplicationEventPublisher eventPublisher;


    public static final String SOURCE_TYPE = "LEAD";


    private FormTokenService tokenService;

    public LeadFormService(LeadFormRepository repository, FormTokenService tokenService){
        this.repository = repository;
        this.tokenService = tokenService;
    }

    private LeadForm fromRequest(LeadFormRequest request){
        LeadForm leadForm = new LeadForm();
        leadForm.setFormName(request.getFormName());
        leadForm.setTitle(request.getTitle());
        leadForm.setFields(request.getFields());
        leadForm.setActive(request.isActive());
        leadForm.setExpiresAt(request.getExpiresAt());
        return leadForm;
    }
    
    @Transactional
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public LeadFormDTO createForm(String organizationId, LeadFormRequest request, CrmUserDetails user){

        LeadForm form = fromRequest(request);
        form.setOrgId(organizationId);
        form.setCreatedBy(user.getId());
        form.setCreatedAt(Instant.now());

        LeadForm saved = this.repository.save(form);
        eventPublisher.publishEvent(new CrudEvent(this, user, CRUD.CREATE, SOURCE_TYPE));

        return new LeadFormDTO(saved);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public List<LeadFormPreviewDTO> getForms(String organizationId) {
        List<LeadFormPreviewDTO> results = this.repository.getSummary(organizationId);
        Instant now = Instant.now();
        if(results != null){
            for(LeadFormPreviewDTO dto : results){                
                Instant expiration = dto.getExpirationDate();
                if(expiration == null){
                    dto.setUrl(generateFormURL(dto.getFormId(),organizationId, expiration));
                }else if(expiration.isAfter(now)){
                    dto.setUrl(generateFormURL(dto.getFormId(),organizationId, expiration));
                }
            }
        }
        return results;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public LeadFormDTO getForm(String organizationId, String formId) {
        return new LeadFormDTO(findForm(formId, organizationId));
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public LeadFormDTO updateForm(
            String organizationId,
            String formId,
            LeadFormRequest request,
            CrmUserDetails user
    ) {
        LeadForm form = findForm(formId, organizationId);
        form.setFormName(request.getFormName());
        form.setTitle(request.getTitle());
        form.setFields(request.getFields());
        form.setActive(request.isActive());
        form.setExpiresAt(request.getExpiresAt());

        LeadForm saved = repository.save(form);
        eventPublisher.publishEvent(new CrudEvent(this, user, CRUD.UPDATE, SOURCE_TYPE));
        return new LeadFormDTO(saved);
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public void deleteForm(String organizationId, String formId, CrmUserDetails user) {
        LeadForm form = findForm(formId, organizationId);
        repository.delete(form);
        eventPublisher.publishEvent(new CrudEvent(this, user, CRUD.DELETE, SOURCE_TYPE));
    }

    private LeadForm findForm(String formId, String organizationId) {
        return repository.findByIdAndOrgId(formId, organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Lead form not found: " + formId));
    }

    protected String generateToken(String formId, Instant expiresAt){
        return this.tokenService.generate(formId, expiresAt);
    }

    public String generateFormURL(String formId, String organizationId, Instant expiration){
        String baseUrl = this.formBaseURL;
        if(baseUrl.endsWith("/"))
            baseUrl = baseUrl.substring(0, baseUrl.length()-1);
        if(expiration == null)
            expiration = Instant.now().plus(365*6, ChronoUnit.DAYS);
        //String token = generateToken(formId, expiration);
        return baseUrl + "/" + formId;
    }





}
