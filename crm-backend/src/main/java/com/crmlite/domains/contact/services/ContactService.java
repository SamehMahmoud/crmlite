package com.crmlite.domains.contact.services;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.Set;

import org.opentmf.commons.patch.JsonPatch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.crmlite.domains.auth.services.CrmUserDetails;
import com.crmlite.domains.auth.repos.UserRepository;
import com.crmlite.domains.contact.dto.AddressRequest;
import com.crmlite.domains.contact.dto.ContactDTO;
import com.crmlite.domains.contact.dto.ContactPreviewDTO;
import com.crmlite.domains.contact.dto.NewContactRequest;
import com.crmlite.domains.contact.entities.Address;
import com.crmlite.domains.contact.entities.Company;
import com.crmlite.domains.contact.entities.Contact;
import com.crmlite.domains.contact.repos.CompanyRepository;
import com.crmlite.domains.contact.repos.ContactRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class ContactService {

    public enum AddressSlot {
        PRIMARY,
        SECONDARY
    }

    private final ContactRepository contactRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final AddressService addressService;
    private Validator validator;

    private JsonMapper mapper;

    public ContactService(
        ContactRepository contactRepository
        , CompanyRepository companyRepository
        , UserRepository userRepository
        , AddressService addressService,
        Validator validator
    ) {
        this.contactRepository = contactRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.addressService = addressService;
        this.mapper = new JsonMapper();
        this.validator = validator;
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p2)")
    public ContactDTO createContact(NewContactRequest request, CrmUserDetails creator, String orgId) {
        validateRequest(request);

        Contact contact = new Contact();
        applyRequest(contact, request, orgId);
        contact.setOrgId(orgId);
        contact.setCreatedBy(creator == null ? null : creator.getId());
        return toContactDTO(contactRepository.save(contact));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public Page<ContactDTO> getContacts(String orgId, Pageable pageable) {
        return contactRepository.findAllByOrgId(orgId, pageable)
                .map(this::toContactDTO);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p0)")
    public Page<ContactPreviewDTO> getContactPreviews(String orgId, Pageable pageable) {
        return contactRepository.findContactPreviewsByOrgId(orgId, pageable);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p1)")
    public ContactDTO getContact(String contactId, String orgId) {
        return toContactDTO(findContact(contactId, orgId));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@organizationAuthorization.isMember(#p1)")
    public Address getContactAddress(String contactId, String orgId, AddressSlot slot) {
        Contact contact = findContact(contactId, orgId);
        return getAddress(contact, slot);
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p3)")
    public Address createContactAddress(String contactId, AddressSlot slot, AddressRequest request, String orgId) {
        if (request == null) {
            throw new IllegalArgumentException("Address request is required");
        }

        Contact contact = findContact(contactId, orgId);
        if (getAddress(contact, slot) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    addressLabel(slot) + " address already exists for contact: " + contactId);
        }

        Address address = addressService.resolveAddress(request, null);
        setAddress(contact, slot, address);
        contactRepository.save(contact);
        return address;
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p3)")
    public Address updateContactAddress(String contactId, AddressSlot slot, AddressRequest request, String orgId) {
        if (request == null) {
            throw new IllegalArgumentException("Address request is required");
        }

        Contact contact = findContact(contactId, orgId);
        Address existingAddress = getAddress(contact, slot);
        if (existingAddress == null) {
            throw new EntityNotFoundException(addressLabel(slot) + " address not found for contact: " + contactId);
        }

        Address address = addressService.resolveAddress(request, existingAddress);
        setAddress(contact, slot, address);
        contactRepository.save(contact);
        return address;
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p2)")
    public void deleteContactAddress(String contactId, AddressSlot slot, String orgId) {
        Contact contact = findContact(contactId, orgId);
        setAddress(contact, slot, null);
        contactRepository.save(contact);
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p2)")
    public ContactDTO updateContact(String contactId, NewContactRequest request, String orgId) {
        validateRequest(request);

        Contact contact = findContact(contactId, orgId);
        applyRequest(contact, request, orgId);
        return toContactDTO(contactRepository.save(contact));
    }


    @Transactional
    @PreAuthorize("@organizationAuthorization.isMember(#p1)")
    public ContactDTO patchContact(String contactId, String orgId, JsonPatch patch){
        
            Contact existingContact = this.findContact(contactId, orgId);

            NewContactRequest existingContactDTO = this.mapper.convertValue(existingContact, NewContactRequest.class);

            JsonNode targetJson = this.mapper.convertValue(existingContactDTO, JsonNode.class);

            JsonNode patchedJson = patch.apply(targetJson);

            NewContactRequest updatedDTO = mapper.treeToValue(patchedJson, NewContactRequest.class);

            Set<ConstraintViolation<NewContactRequest>> violations = this.validator.validate(updatedDTO);

            if(violations != null && !violations.isEmpty()){
                throw new ConstraintViolationException(violations);
            }

            applyRequest(existingContact, updatedDTO, orgId);

            return toContactDTO(contactRepository.save(existingContact));
    }

    @Transactional
    @PreAuthorize("@organizationAuthorization.isAdmin(#p1)")
    public void deleteContact(String contactId, String orgId) {
        contactRepository.delete(findContact(contactId, orgId));
    }

    private void applyRequest(Contact contact, NewContactRequest request, String orgId) {
        contact.setFirstName(request.getFirstName());
        contact.setLastName(request.getLastName());
        contact.setPreNameTitle(request.getPreNameTitle());
        contact.setJobTitle(request.getJobTitle());
        contact.setGender(request.getGender());
        contact.setBirthDate(request.getBirthDate());
        contact.setPhone(request.getPhone());
        contact.setEmail(request.getEmail());
        contact.setOtherContactInfo(request.getOtherContactInfo());
        contact.setNotes(request.getNotes());
        String companyId = request.getCompanyId();
        contact.setCompany(companyId == null || companyId.isBlank() ? null : findCompany(companyId, orgId));
    }

    private Company findCompany(String companyId, String orgId) {
        return companyRepository.findByIdAndOrgId(companyId, orgId)
                .orElseThrow(() -> new EntityNotFoundException("Company not found: " + companyId));
    }

    private Contact findContact(String contactId, String orgId) {
        return contactRepository.findByIdAndOrgId(contactId, orgId)
                .orElseThrow(() -> new EntityNotFoundException("Contact not found: " + contactId));
    }

    private Address getAddress(Contact contact, AddressSlot slot) {
        return slot == AddressSlot.PRIMARY ? contact.getPrimaryAddress() : contact.getSecondaryAddress();
    }

    private ContactDTO toContactDTO(Contact contact) {
        String createdByUsername = contact.getCreatedBy() == null
                ? null
                : userRepository.findById(contact.getCreatedBy())
                        .map(user -> user.getUsername())
                        .orElse(null);
        return new ContactDTO(contact, createdByUsername);
    }

    private void setAddress(Contact contact, AddressSlot slot, Address address) {
        if (slot == AddressSlot.PRIMARY) {
            contact.setPrimaryAddress(address);
        } else {
            contact.setSecondaryAddress(address);
        }
    }

    private String addressLabel(AddressSlot slot) {
        return slot == AddressSlot.PRIMARY ? "Primary" : "Secondary";
    }

    private void validateRequest(NewContactRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Contact request is required");
        }
    }

}
