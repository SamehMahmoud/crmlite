package com.sameh.crm.backend.services;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;

import com.crmlite.domains.auth.repos.UserRepository;
import com.crmlite.domains.auth.services.AccessTokenService;
import com.crmlite.domains.auth.services.CrmUserDetails;
import com.crmlite.domains.auth.services.CrmUserDetailsService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;


import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class AccessTokenServiceTest {


    private AccessTokenService accessTokenService;

    private static final String SECRET = "this-is-a-very-long-access-token-secret-key";

    private static final long EXPIRATION = 1L;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CrmUserDetailsService userDetailsService;

    @BeforeEach
    void setup(){

        this.accessTokenService = new AccessTokenService(this.userDetailsService);

        ReflectionTestUtils.setField(this.accessTokenService, "secret", SECRET);

        ReflectionTestUtils.setField(this.accessTokenService, "expirationHours", EXPIRATION);

    }

    @Test 
    void shouldGenerateValidAccessToken(){

        Instant beforeGeneration = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        
        CrmUserDetails details = new CrmUserDetails("id-of-user", "sameh001" , "hashed-password", true, "firstNAME", "LASTNAME");

        String token = accessTokenService.generate(details);

        Instant afterGeneration = Instant.now().truncatedTo(ChronoUnit.SECONDS);

        Claims claims = Jwts.parser().verifyWith(getSecretKey()).build().parseSignedClaims(token).getPayload();

        assertEquals(details.getId(), claims.getSubject());

        assertNotNull(claims.getId());

        assertNotNull(claims.getIssuedAt());

        assertNotNull(claims.getExpiration());

        Instant issueAt = claims.getIssuedAt().toInstant();

        Instant expiration = claims.getExpiration().toInstant();

        assertFalse(issueAt.isBefore(beforeGeneration));

        assertFalse(issueAt.isAfter(afterGeneration));

        assertEquals(EXPIRATION * 60 * 60, expiration.getEpochSecond()  - issueAt.getEpochSecond());

        System.out.println("tested ----------------------------------------");

    }

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }


    @Test
    void shouldNotAcceptTokenSignedWithDifferentSecret() {

        CrmUserDetails userDetails =
                new CrmUserDetails(
                        "user-123",
                        "sameh",
                        "hashed-password",
                        true,
                        "",""
                );

        String token =
                accessTokenService.generate(userDetails);

        String differentSecret =
                "this-is-a-different-access-token-secret-key";

        SecretKey differentKey =
                Keys.hmacShaKeyFor(
                        differentSecret.getBytes(StandardCharsets.UTF_8)
                );

        assertThrows(
                Exception.class,
                () -> Jwts.parser()
                        .verifyWith(differentKey)
                        .build()
                        .parseSignedClaims(token)
        );
    }    


    

}
