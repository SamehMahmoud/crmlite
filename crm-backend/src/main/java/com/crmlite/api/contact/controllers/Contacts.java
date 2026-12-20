package com.crmlite.api.contact.controllers;


import org.opentmf.commons.patch.JsonPatch;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crmlite.common.Constant;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.contact.dto.ContactDTO;
import com.crmlite.api.contact.dto.ContactPageDTO;
import com.crmlite.api.contact.dto.ContactPreviewDTO;
import com.crmlite.api.contact.dto.NewContactRequest;
import com.crmlite.api.contact.services.ContactService;


import jakarta.validation.Valid;

@RestController
@RequestMapping(Constant.API_PATH + "/organizations/{organizationId}/contacts")
public class Contacts {

    private final ContactService contactService;

    public Contacts(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<ContactDTO> createContact(
            @PathVariable String organizationId,
            @AuthenticationPrincipal CrmUserDetails userDetails,
            @Valid @RequestBody NewContactRequest request
    ) {
        ContactDTO response = contactService.createContact(request, userDetails, organizationId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<ContactPageDTO> getContacts(
            @PathVariable String organizationId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize
    ) {
        if (page < 0 || pageSize < 1 || pageSize > 100) {
            return ResponseEntity.badRequest().build();
        }

        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("lastName").ascending()
                .and(Sort.by("firstName").ascending())
                .and(Sort.by("id").ascending()));
        Page<ContactPreviewDTO> contacts = contactService.getContactPreviews(organizationId, pageable);
        return ResponseEntity.ok(new ContactPageDTO(contacts));
    }

    @GetMapping("/{contactId}")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<ContactDTO> getContact(
            @PathVariable String organizationId,
            @PathVariable String contactId
    ) {
        return ResponseEntity.ok(contactService.getContact(contactId, organizationId));
    }

    @PutMapping("/{contactId}")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<ContactDTO> updateContact(
            @PathVariable String organizationId,
            @PathVariable String contactId,
            @Valid @RequestBody NewContactRequest request
    ) {
        return ResponseEntity.ok(contactService.updateContact(contactId, request, organizationId));
    }


    @DeleteMapping("/{contactId}")
    @PreAuthorize("@organizationAuthorization.isAdmin(#p0)")
    public ResponseEntity<Void> deleteContact(
            @PathVariable String organizationId,
            @PathVariable String contactId
    ) {
        contactService.deleteContact(contactId, organizationId);
        return ResponseEntity.noContent().build();
    }


    @PatchMapping("/{contactId}")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<ContactDTO> patchContact(
            @PathVariable String organizationId,
            @PathVariable String contactId,
            @RequestBody String patchRow){

            JsonPatch patchObject = JsonPatch.fromJson(patchRow);
            
            return ResponseEntity.ok(contactService.patchContact(contactId, organizationId, patchObject));
           
    }

}
