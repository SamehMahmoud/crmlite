package com.crmlite.domains.contact.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import com.crmlite.domains.contact.dto.ContactPreviewDTO;
import com.crmlite.domains.contact.entities.Contact;

@Repository
public interface ContactRepository extends JpaRepository<Contact, String> {
    @EntityGraph(attributePaths = "company")
    Page<Contact> findAllByOrgId(String orgId, Pageable pageable);

    @Query("""
            SELECT new com.crmlite.domains.contact.dto.ContactPreviewDTO(
                c.id,
                c.firstName,
                c.lastName,
                c.phone,
                c.email,
                c.jobTitle,
                c.preNameTitle
            )
            FROM Contact c
            WHERE c.orgId = :orgId
            """)
    Page<ContactPreviewDTO> findContactPreviewsByOrgId(
            @Param("orgId") String orgId,
            Pageable pageable);

    @EntityGraph(attributePaths = "company")
    Optional<Contact> findByIdAndOrgId(String id, String orgId);
}
