package com.crmlite.domains.contact.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import com.crmlite.domains.contact.entities.Contact;

@Repository
public interface ContactRepository extends JpaRepository<Contact, String> {
    Page<Contact> findAllByOrgId(String orgId, Pageable pageable);

    Optional<Contact> findByIdAndOrgId(String id, String orgId);
}
