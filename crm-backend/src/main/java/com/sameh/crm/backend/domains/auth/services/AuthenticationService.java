package com.sameh.crm.backend.domains.auth.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sameh.crm.backend.domains.auth.dto.AuthenticationRequest;
import com.sameh.crm.backend.domains.auth.dto.AuthenticationResponse;

@Service 
public class AuthenticationService {


    private AuthenticationManager authenticationManager;
    
    private AccessTokenService accessTokenService;

    private RefreshTokenService refreshTokenService;



    @Autowired
    public AuthenticationService(AuthenticationManager authenticationManager, AccessTokenService accessTokenService, RefreshTokenService refreshTokenService) {
        this.authenticationManager = authenticationManager;
        this.accessTokenService = accessTokenService;
        this.refreshTokenService = refreshTokenService;
    }


    public AuthenticationResponse authenticate(AuthenticationRequest request){

        Authentication authToken = new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), request.getPassword());

        Authentication authentication = this.authenticationManager.authenticate(authToken);

        CrmUserDetails crmUserDetails = (CrmUserDetails)authentication.getPrincipal();

        String accessToken = this.accessTokenService.generate(crmUserDetails);

        String refreshToken = this.refreshTokenService.generate(crmUserDetails);

        AuthenticationResponse response = new AuthenticationResponse(accessToken, refreshToken);

        return response;
    }

    @Transactional
    public AuthenticationResponse refresh(String refreshToken){

        CrmUserDetails userDetails = this.refreshTokenService.validate(refreshToken);

        this.refreshTokenService.revoke(refreshToken);

        String accessToken = this.accessTokenService.generate(userDetails);

        String newRefreshToken = this.refreshTokenService.generate(userDetails);

        return new AuthenticationResponse(accessToken, newRefreshToken);

    }

    

}
