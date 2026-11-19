package com.crmlite.domains.contact.services;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crmlite.domains.auth.services.CrmUserDetails;
import com.crmlite.domains.contact.dto.AddressRequest;
import com.crmlite.domains.contact.dto.ContactDTO;
import com.crmlite.domains.contact.dto.NewContactRequest;
import com.crmlite.domains.contact.entities.Address;
import com.crmlite.domains.contact.entities.Contact;
import com.crmlite.domains.contact.repos.AddressRepository;
import com.crmlite.domains.contact.repos.ContactRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ContactService {

    private final ContactRepository contactRepository;
    private final AddressRepository addressRepository;

    public ContactService(ContactRepository contactRepository, AddressRepository addressRepository) {
        this.contactRepository = contactRepository;
        this.addressRepository = addressRepository;
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p2)")
    public ContactDTO createContact(NewContactRequest request, CrmUserDetails creator, String orgId) {
        validateRequest(request);

        Contact contact = new Contact();
        applyRequest(contact, request);
        contact.setOrgId(orgId);
        contact.setCreatedBy(creator == null ? null : creator.getId());
        contact.setPrimaryAddress(resolveAddress(request.getPrimaryAddress(), null));
        contact.setSecondaryAddress(resolveAddress(request.getSecondaryAddress(), null));
        return new ContactDTO(contactRepository.save(contact));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public Page<ContactDTO> getContacts(String orgId, Pageable pageable) {
        return contactRepository.findAllByOrgId(orgId, pageable)
                .map(ContactDTO::new);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p1)")
    public ContactDTO getContact(String contactId, String orgId) {
        return new ContactDTO(findContact(contactId, orgId));
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p2)")
    public ContactDTO updateContact(String contactId, NewContactRequest request, String orgId) {
        validateRequest(request);

        Contact contact = findContact(contactId, orgId);
        applyRequest(contact, request);
        contact.setPrimaryAddress(resolveAddress(request.getPrimaryAddress(), contact.getPrimaryAddress()));
        contact.setSecondaryAddress(resolveAddress(request.getSecondaryAddress(), contact.getSecondaryAddress()));
        return new ContactDTO(contactRepository.save(contact));
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isAdmin(#p1)")
    public void deleteContact(String contactId, String orgId) {
        contactRepository.delete(findContact(contactId, orgId));
    }

    private Address resolveAddress(AddressRequest request, Address existingAddress) {
        if (request == null) {
            return null;
        }

        Address address = existingAddress == null ? new Address() : existingAddress;
        address.setCountry(request.getCountry());
        address.setState(request.getState());
        address.setCity(request.getCity());
        address.setDistrict(request.getDistrict());
        address.setStreet(request.getStreet());
        address.setBuildingNumber(request.getBuildingNumber());
        address.setFloorNumber(request.getFloorNumber());
        address.setFlatNumber(request.getFlatNumber());
        address.setPostalCode(request.getPostalCode());
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());

        return addressRepository.save(address);
    }

    private void applyRequest(Contact contact, NewContactRequest request) {
        contact.setFirstName(request.getFirstName());
        contact.setLastName(request.getLastName());
        contact.setPreNameTitle(request.getPreNameTitle());
        contact.setGender(request.getGender());
        contact.setBirthDate(request.getBirthDate());
        contact.setPhone(request.getPhone());
        contact.setEmail(request.getEmail());
        contact.setOtherContactInfo(request.getOtherContactInfo());
        contact.setNotes(request.getNotes());
    }

    private Contact findContact(String contactId, String orgId) {
        return contactRepository.findByIdAndOrgId(contactId, orgId)
                .orElseThrow(() -> new EntityNotFoundException("Contact not found: " + contactId));
    }

    private void validateRequest(NewContactRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Contact request is required");
        }
    }
}
