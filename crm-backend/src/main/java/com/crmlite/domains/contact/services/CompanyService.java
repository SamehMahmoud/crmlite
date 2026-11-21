package com.crmlite.domains.contact.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crmlite.domains.auth.services.CrmUserDetails;
import com.crmlite.domains.contact.dto.CompanyDTO;
import com.crmlite.domains.contact.dto.NewCompanyDTO;
import com.crmlite.domains.contact.entities.Company;
import com.crmlite.domains.contact.repos.CompanyRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository repository) {
        this.companyRepository = repository;
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p2)")
    public CompanyDTO createCompany(NewCompanyDTO request, CrmUserDetails creator, String orgId) {
        validateRequest(request);

        Company company = new Company();
        applyRequest(company, request);
        company.setOrgId(orgId);
        company.setCreatedBy(creator == null ? null : creator.getId());
        return new CompanyDTO(companyRepository.save(company));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public Page<CompanyDTO> getCompanies(String orgId, Pageable pageable) {
        return companyRepository.findAllByOrgId(orgId, pageable)
                .map(CompanyDTO::new);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p1)")
    public CompanyDTO getCompany(String companyId, String orgId) {
        return new CompanyDTO(findCompany(companyId, orgId));
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p2)")
    public CompanyDTO updateCompany(String companyId, NewCompanyDTO request, String orgId) {
        validateRequest(request);

        Company company = findCompany(companyId, orgId);
        applyRequest(company, request);
        return new CompanyDTO(companyRepository.save(company));
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isAdmin(#p1)")
    public void deleteCompany(String companyId, String orgId) {
        companyRepository.delete(findCompany(companyId, orgId));
    }

    private void applyRequest(Company company, NewCompanyDTO request) {
        company.setName(request.getName());
        company.setCommercialNumber(request.getCommercialNumber());
        company.setTaxNumber(request.getTaxNumber());
        company.setBusinessCategory(request.getBusinessCategory());
        company.setSicCode(request.getSicCode());
        company.setPhone(request.getPhone());
        company.setFax(request.getFax());
        company.setEmail(request.getEmail());
        company.setWebsite(request.getWebsite());
    }

    private Company findCompany(String companyId, String orgId) {
        return companyRepository.findByIdAndOrgId(companyId, orgId)
                .orElseThrow(() -> new EntityNotFoundException("Company not found: " + companyId));
    }

    private void validateRequest(NewCompanyDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Company request is required");
        }
    }
}
