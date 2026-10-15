package com.sameh.crm.backend.domains.auth.repos;



import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sameh.crm.backend.domains.auth.entities.User;

@Repository
public interface UserRepository extends JpaRepository<User,String> {

    public boolean existsByUsernameOrEmail(String username, String email);

    public Optional<User> findByEmail(String email);

    public Optional<User> findByUsername(String username);

}
