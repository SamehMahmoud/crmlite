package com.sameh.crm.backend.domains.auth.repos;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sameh.crm.backend.domains.auth.entities.RefreshToken;


@Repository 
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {

    public Optional<RefreshToken> findByTokenHash(String hash);

    
    @Modifying
    @Query("UPDATE RefreshToken r SET r.revokedAt = :revokedAt WHERE r.id = :id AND r.revokedAt IS NULL")
    public int revokeIfActive(@Param("id") String tokenId, @Param("revokedAt") Instant revokedAt);

}
