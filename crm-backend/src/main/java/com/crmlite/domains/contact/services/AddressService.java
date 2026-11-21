package com.crmlite.domains.contact.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crmlite.domains.contact.dto.AddressRequest;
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

    @Transactional
    public Address resolveAddress(AddressRequest request, Address existingAddress) {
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

        return existingAddress == null ? createAddress(address) : addressRepository.save(address);
    }

}
