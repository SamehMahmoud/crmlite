package com.crmlite.api.contact.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crmlite.common.Constant;
import com.crmlite.api.contact.dto.AddressDTO;
import com.crmlite.api.contact.dto.AddressRequest;
import com.crmlite.api.contact.entities.Address;
import com.crmlite.api.contact.services.ContactService;
import com.crmlite.api.contact.services.ContactService.AddressSlot;

import jakarta.validation.Valid;

@RestController
@RequestMapping(Constant.API_PATH + "/organizations/{organizationId}/contacts/{contactId}/address")
public class ContactAddresses {

    private final ContactService contactService;

    public ContactAddresses(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping("/primary")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<AddressDTO> getPrimaryAddress(
            @PathVariable String organizationId,
            @PathVariable String contactId
    ) {
        Address address = contactService.getContactAddress(contactId, organizationId, AddressSlot.PRIMARY);
        return address == null
                ? ResponseEntity.noContent().<AddressDTO>build()
                : ResponseEntity.ok(new AddressDTO(address));
    }

    @PostMapping("/primary")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<AddressDTO> createPrimaryAddress(
            @PathVariable String organizationId,
            @PathVariable String contactId,
            @Valid @RequestBody AddressRequest request
    ) {
        AddressDTO response = new AddressDTO(contactService.createContactAddress(
                contactId, AddressSlot.PRIMARY, request, organizationId));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/primary")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<AddressDTO> updatePrimaryAddress(
            @PathVariable String organizationId,
            @PathVariable String contactId,
            @Valid @RequestBody AddressRequest request
    ) {
        return ResponseEntity.ok(new AddressDTO(contactService.updateContactAddress(
                contactId, AddressSlot.PRIMARY, request, organizationId)));
    }

    @DeleteMapping("/primary")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<Void> deletePrimaryAddress(
            @PathVariable String organizationId,
            @PathVariable String contactId
    ) {
        contactService.deleteContactAddress(contactId, AddressSlot.PRIMARY, organizationId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/secondary")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<AddressDTO> getSecondaryAddress(
            @PathVariable String organizationId,
            @PathVariable String contactId
    ) {
        Address address = contactService.getContactAddress(contactId, organizationId, AddressSlot.SECONDARY);
        return address == null
                ? ResponseEntity.noContent().<AddressDTO>build()
                : ResponseEntity.ok(new AddressDTO(address));
    }

    @PostMapping("/secondary")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<AddressDTO> createSecondaryAddress(
            @PathVariable String organizationId,
            @PathVariable String contactId,
            @Valid @RequestBody AddressRequest request
    ) {
        AddressDTO response = new AddressDTO(contactService.createContactAddress(
                contactId, AddressSlot.SECONDARY, request, organizationId));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/secondary")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<AddressDTO> updateSecondaryAddress(
            @PathVariable String organizationId,
            @PathVariable String contactId,
            @Valid @RequestBody AddressRequest request
    ) {
        return ResponseEntity.ok(new AddressDTO(contactService.updateContactAddress(
                contactId, AddressSlot.SECONDARY, request, organizationId)));
    }

    @DeleteMapping("/secondary")
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public ResponseEntity<Void> deleteSecondaryAddress(
            @PathVariable String organizationId,
            @PathVariable String contactId
    ) {
        contactService.deleteContactAddress(contactId, AddressSlot.SECONDARY, organizationId);
        return ResponseEntity.noContent().build();
    }
}
