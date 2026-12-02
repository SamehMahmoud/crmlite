package com.crmlite.api.contact.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crmlite.api.contact.entities.Address;

@Repository
public interface AddressRepository extends JpaRepository<Address, String> {
}
