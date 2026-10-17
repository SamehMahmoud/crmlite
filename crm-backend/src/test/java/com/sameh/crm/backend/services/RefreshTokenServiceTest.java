package com.sameh.crm.backend.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cglib.core.ReflectUtils;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

import com.sameh.crm.backend.domains.auth.entities.RefreshToken;
import com.sameh.crm.backend.domains.auth.entities.User;
import com.sameh.crm.backend.domains.auth.exceptions.TokenValidationException;
import com.sameh.crm.backend.domains.auth.repos.RefreshTokenRepository;
import com.sameh.crm.backend.domains.auth.services.CrmUserDetails;
import com.sameh.crm.backend.domains.auth.services.CrmUserDetailsService;
import com.sameh.crm.backend.domains.auth.services.RefreshTokenService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenServiceTest {


    @Mock 
    private RefreshTokenRepository refreshTokenRepository;
    @Mock 
    private CrmUserDetailsService crmUserDetailsService;
    @InjectMocks
    private RefreshTokenService refreshTokenService;

    private static String REFRESH_SECRET = "0123456789012345678901234567890123456789012345678901234567890123";
    private static final long EXPIRATION_HOURS = 24;


    @BeforeEach
    void setup(){
        ReflectionTestUtils.setField(refreshTokenService, "secret", REFRESH_SECRET);
        ReflectionTestUtils.setField(refreshTokenService, "expirationHourse", EXPIRATION_HOURS);
    }

    @Test
    void generateShouldCreateAndPersistRefreshToken() {

        String userId = "user-123";

        User user = new User();
        user.setId(userId);

        CrmUserDetails crmUserDetails = new CrmUserDetails(user);

        Instant beforeGeneration = Instant.now();

        String token = this.refreshTokenService.generate(crmUserDetails);

        Instant afterGeneration = Instant.now();

        assertNotNull(token);
        
        ArgumentCaptor<RefreshToken> argumentCaptor = ArgumentCaptor.forClass(RefreshToken.class);

        

        verify(refreshTokenRepository).save(argumentCaptor.capture());

        RefreshToken savedToken = argumentCaptor.getValue();
        

        assertEquals(userId, savedToken.getUserId());
        assertNotNull(savedToken.getId());
        assertNotNull(savedToken.getTokenHash());
        assertNotNull(savedToken.getCreatedAt());
        assertNotNull(savedToken.getExpiresAt());
        assertNull(savedToken.getRevokedAt());

        assertFalse(savedToken.getCreatedAt().isBefore(beforeGeneration));
        assertFalse(savedToken.getCreatedAt().isAfter(afterGeneration));

        Instant expectedExpiration =
                savedToken.getCreatedAt().plus(EXPIRATION_HOURS, ChronoUnit.HOURS);

        assertEquals(expectedExpiration, savedToken.getExpiresAt());

        Claims claims = parseToken(token,REFRESH_SECRET );
        assertEquals(userId, claims.getSubject());
        assertEquals(savedToken.getId(), claims.getId());
        assertEquals(savedToken.getExpiresAt().truncatedTo(ChronoUnit.SECONDS), claims.getExpiration().toInstant());
        assertNotEquals(token, savedToken.getTokenHash());

    }

    private Claims parseToken(String token, String key){
        Claims claims =
                Jwts.parser()
                        .verifyWith(
                                Keys.hmacShaKeyFor(
                                        key.getBytes()
                                )
                        )
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

        return claims;

    }

    @Test
    void validateShouldRejectUnknownToken() {

        String token = "some-invalid-token";
/* 
        when(refreshTokenRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.empty());
*/
        assertThrows(
                TokenValidationException.class,
                () -> refreshTokenService.validate(token)
        );

        verify(crmUserDetailsService, never())
                .findByUserId(anyString());
    }

    @Test
    void validateShouldRejectRevokedToken() {

        String userId = "user-123";

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        CrmUserDetails userDetails = new CrmUserDetails(user);

        String token = refreshTokenService.generate(userDetails);

        ArgumentCaptor<RefreshToken> captor =
                ArgumentCaptor.forClass(RefreshToken.class);

        verify(refreshTokenRepository).save(captor.capture());

        RefreshToken savedToken = captor.getValue();

        savedToken.setRevokedAt(Instant.now());

        when(refreshTokenRepository.findByTokenHash(
                savedToken.getTokenHash()
        )).thenReturn(Optional.of(savedToken));

        assertThrows(
                TokenValidationException.class,
                () -> refreshTokenService.validate(token)
        );

        verify(crmUserDetailsService, never())
                .findByUserId(anyString());
    }

    @Test
    void validateShouldRejectUserWithWrongSubject() {

        String tokenUserId = "user-123";
        String databaseUserId = "user-456";

        User tokenUser = mock(User.class);
        when(tokenUser.getId()).thenReturn(tokenUserId);

        CrmUserDetails userDetails =
                new CrmUserDetails(tokenUser);

        String token =
                refreshTokenService.generate(userDetails);

        ArgumentCaptor<RefreshToken> captor =
                ArgumentCaptor.forClass(RefreshToken.class);

        verify(refreshTokenRepository).save(captor.capture());

        RefreshToken savedToken = captor.getValue();

        savedToken.setUserId(databaseUserId);

        when(refreshTokenRepository.findByTokenHash(
                savedToken.getTokenHash()
        )).thenReturn(Optional.of(savedToken));

        assertThrows(
                TokenValidationException.class,
                () -> refreshTokenService.validate(token)
        );

        verify(crmUserDetailsService, never())
                .findByUserId(anyString());
    }

    @Test
    void validateShouldRejectUserWithWrongTokenId() {

        String userId = "user-123";

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        CrmUserDetails userDetails =
                new CrmUserDetails(user);

        String token =
                refreshTokenService.generate(userDetails);

        ArgumentCaptor<RefreshToken> captor =
                ArgumentCaptor.forClass(RefreshToken.class);

        verify(refreshTokenRepository).save(captor.capture());

        RefreshToken savedToken = captor.getValue();

        savedToken.setId("different-token-id");

        when(refreshTokenRepository.findByTokenHash(
                savedToken.getTokenHash()
        )).thenReturn(Optional.of(savedToken));

        assertThrows(
                TokenValidationException.class,
                () -> refreshTokenService.validate(token)
        );

        verify(crmUserDetailsService, never())
                .findByUserId(anyString());
    }

    @Test
    void validateShouldRejectDisabledUser() {

        String userId = "user-123";

        User tokenUser = mock(User.class);
        when(tokenUser.getId()).thenReturn(userId);

        CrmUserDetails enabledUserDetails =
                new CrmUserDetails(tokenUser);

        String token =
                refreshTokenService.generate(enabledUserDetails);

        ArgumentCaptor<RefreshToken> captor =
                ArgumentCaptor.forClass(RefreshToken.class);

        verify(refreshTokenRepository).save(captor.capture());

        RefreshToken savedToken = captor.getValue();

        when(refreshTokenRepository.findByTokenHash(
                savedToken.getTokenHash()
        )).thenReturn(Optional.of(savedToken));

        CrmUserDetails disabledUser =
                mock(CrmUserDetails.class);

        when(disabledUser.isEnabled()).thenReturn(false);

        when(crmUserDetailsService.findByUserId(userId))
                .thenReturn(disabledUser);

        assertThrows(
                TokenValidationException.class,
                () -> refreshTokenService.validate(token)
        );
    }

    @Test
    void revokeShouldRevokeActiveToken() {

        String tokenId = "refresh-token-id";

        RefreshToken refreshToken =
                mock(RefreshToken.class);

        when(refreshToken.getId())
                .thenReturn(tokenId);

        when(refreshToken.getRevokedAt())
                .thenReturn(null);

        when(refreshTokenRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.of(refreshToken));

        when(refreshTokenRepository.revokeIfActive(
                eq(tokenId),
                any(Instant.class)
        )).thenReturn(1);

        refreshTokenService.revoke("some-token");

        ArgumentCaptor<Instant> instantCaptor =
                ArgumentCaptor.forClass(Instant.class);

        verify(refreshTokenRepository).revokeIfActive(
                eq(tokenId),
                instantCaptor.capture()
        );

        verify(refreshToken)
                .setRevokedAt(instantCaptor.getValue());
    }

    @Test
    void revokeShouldRejectAlreadyRevokedToken() {

        Instant revokedAt = Instant.now();

        RefreshToken refreshToken =
                mock(RefreshToken.class);

        when(refreshToken.getRevokedAt())
                .thenReturn(revokedAt);

        when(refreshTokenRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.of(refreshToken));

        assertThrows(
                TokenValidationException.class,
                () -> refreshTokenService.revoke("some-token")
        );

        verify(refreshTokenRepository, never())
                .revokeIfActive(
                        anyString(),
                        any(Instant.class)
                );
    }

    @Test
    void revokeShouldRejectWhenAtomicUpdateAffectsZeroRows() {

        String tokenId = "refresh-token-id";

        RefreshToken refreshToken =
                mock(RefreshToken.class);

        when(refreshToken.getId())
                .thenReturn(tokenId);

        when(refreshToken.getRevokedAt())
                .thenReturn(null);

        when(refreshTokenRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.of(refreshToken));

        when(refreshTokenRepository.revokeIfActive(
                eq(tokenId),
                any(Instant.class)
        )).thenReturn(0);

        assertThrows(
                TokenValidationException.class,
                () -> refreshTokenService.revoke("some-token")
        );

        verify(refreshToken, never())
                .setRevokedAt(any(Instant.class));
    }



}
