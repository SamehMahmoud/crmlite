package com.crmlite.api.contact.controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crmlite.common.Constant;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.contact.dto.CompanyDTO;
import com.crmlite.api.contact.dto.CompanyPageDTO;
import com.crmlite.api.contact.dto.NewCompanyDTO;
import com.crmlite.api.contact.services.CompanyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(Constant.API_PATH + "/organizations/{organizationId}/companies")
public class Companies {

    private final CompanyService companyService;

    public Companies(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PostMapping
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<CompanyDTO> createCompany(
            @PathVariable String organizationId,
            @AuthenticationPrincipal CrmUserDetails userDetails,
            @Valid @RequestBody NewCompanyDTO request
    ) {
        CompanyDTO response = companyService.createCompany(request, userDetails, organizationId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<CompanyPageDTO> getCompanies(
            @PathVariable String organizationId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize
    ) {
        if (page < 0 || pageSize < 1 || pageSize > 100) {
            return ResponseEntity.badRequest().build();
        }

        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("name").ascending()
                .and(Sort.by("id").ascending()));
        Page<CompanyDTO> companies = companyService.getCompanies(organizationId, pageable);
        return ResponseEntity.ok(new CompanyPageDTO(companies));
    }

    @GetMapping("/{companyId}")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<CompanyDTO> getCompany(
            @PathVariable String organizationId,
            @PathVariable String companyId
    ) {
        return ResponseEntity.ok(companyService.getCompany(companyId, organizationId));
    }

    @PutMapping("/{companyId}")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<CompanyDTO> updateCompany(
            @PathVariable String organizationId,
            @PathVariable String companyId,
            @Valid @RequestBody NewCompanyDTO request
    ) {
        return ResponseEntity.ok(companyService.updateCompany(companyId, request, organizationId));
    }

    @DeleteMapping("/{companyId}")
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public ResponseEntity<Void> deleteCompany(
            @PathVariable String organizationId,
            @PathVariable String companyId
    ) {
        companyService.deleteCompany(companyId, organizationId);
        return ResponseEntity.noContent().build();
    }
}
