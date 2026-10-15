package com.sameh.crm.backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import com.sameh.crm.backend.domains.auth.dto.AuthenticationRequest;
import com.sameh.crm.backend.domains.auth.dto.AuthenticationResponse;
import com.sameh.crm.backend.domains.auth.services.AccessTokenService;
import com.sameh.crm.backend.domains.auth.services.AuthenticationService;
import com.sameh.crm.backend.domains.auth.services.CrmUserDetails;
import com.sameh.crm.backend.domains.auth.services.RefreshTokenService;

@ExtendWith (MockitoExtension.class)
public class AuthenticationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private AccessTokenService accessTokenService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthenticationService authenticationService;

    private AuthenticationRequest request;
    private CrmUserDetails userDetails;
    
    
    @BeforeEach
    void setUp() {

        request = new AuthenticationRequest();

        request.setUsernameOrEmail("sameh");
        request.setPassword("Password123!");

        userDetails =
                new CrmUserDetails(
                        "user-123",
                        "sameh",
                        "hashed-password",
                        true
                );
    }

    @Test
    void shouldAuthenticateAndGenerateTokens() {

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenReturn(authentication);

        when(authentication.getPrincipal())
                .thenReturn(userDetails);

        when(accessTokenService.generate(userDetails))
                .thenReturn("access-token");

        when(refreshTokenService.generate(userDetails))
                .thenReturn("refresh-token");

        AuthenticationResponse response =
                authenticationService.authenticate(request);

        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());

        verify(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        verify(accessTokenService)
                .generate(userDetails);

        verify(refreshTokenService)
                .generate(userDetails);
    }

    @Test
    void shouldNotGenerateTokensWhenAuthenticationFails() {

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenThrow(
                new RuntimeException("Authentication failed")
        );

        assertThrows(
                RuntimeException.class,
                () -> authenticationService.authenticate(request)
        );

        verify(accessTokenService, never())
                .generate(any(CrmUserDetails.class));

        verify(refreshTokenService, never())
                .generate(any(CrmUserDetails.class));
    }

}
