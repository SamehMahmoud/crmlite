package com.sameh.crm.backend.repositories;


import com.sameh.crm.backend.domains.auth.repos.UserRepository;
import com.sameh.crm.backend.domains.organization.entities.Organization;
import com.sameh.crm.backend.domains.organization.repos.TenantRepository;
import com.sameh.crm.backend.entities.Customer;
import com.sameh.crm.backend.entities.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
public class CustomerRepositoryTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Test
    void shouldSaveCustomer(){
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);

        User detachedUser = new User(
                "AhmedKamal" + uniqueSuffix,
                "002010369311004",
                "test" + uniqueSuffix + "@gmail.com"
        );
        detachedUser.setFirstName("Ahmed");
        detachedUser.setLastName("Ali");
        detachedUser.setPasswordHash("dasdasldjalskdjlakshashahs");
        User presistedUser = this.userRepository.save(detachedUser);

        Organization detachedTenant = new Organization(
                "test tenant",
                "tenant" + uniqueSuffix + "@gmail.com",
                "0114151521152",
                null,
                null,
                null,
                null,
                presistedUser.getId()
        );
        Organization presistedTenant = this.tenantRepository.save(detachedTenant);


        String customerName = "Hany Ali";
        Customer detachedCustomer = new Customer(presistedTenant.getId(),Customer.CustomerType.INDIVIDUAL, customerName, presistedUser.getId());
        Customer presistedCustomer = this.customerRepository.save(detachedCustomer);

        assertNotNull(presistedCustomer.getId());

        // load customer
        Customer foundCustomer = this.customerRepository.findById(presistedCustomer.getId()).orElseThrow();

        assertEquals(customerName, foundCustomer.getName());
        assertEquals(Customer.CustomerType.INDIVIDUAL, foundCustomer.getType());
        assertEquals(presistedTenant.getId(), foundCustomer.getOrgId());
        assertEquals(presistedUser.getId(), foundCustomer.getCreatedBy());

    }

}
