package com.crmlite.domains.contact.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crmlite.domains.contact.entities.Address;
import com.crmlite.domains.contact.repos.AddressRepository;

@Service
public class AddressService {

    private final AddressRepository addressRepository;

    public AddressService(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    @Transactional
    public Address createAddress(Address address) {
        if (address == null) {
            throw new IllegalArgumentException("Address is required");
        }

        address.setId(null);
        return addressRepository.save(address);
    }
}