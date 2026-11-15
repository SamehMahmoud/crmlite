package com.sameh.crm.backend.domains.auth.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sameh.crm.backend.domains.auth.dto.AuthenticationRequest;
import com.sameh.crm.backend.domains.auth.dto.AuthenticationResponse;
import com.sameh.crm.backend.domains.auth.dto.RefreshTokenRequest;
import com.sameh.crm.backend.domains.auth.dto.UserDetailsResponse;
import com.sameh.crm.backend.domains.auth.services.AuthenticationService;
import com.sameh.crm.backend.domains.auth.services.CrmUserDetails;

import jakarta.validation.Valid;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.csrf.CsrfToken;
import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class Auth {



    private AuthenticationService authenticationService;

    @Value("${jwt.access.expiration:1}")
    private long accessTokenExpirationHours;

    @Value("${jwt.refresh.expiration:24}")
    private long refreshTokenExpirationHours;

    @Value("${app.auth-cookie.secure:true}")
    private boolean secureCookies;


    @Autowired 
    public Auth(AuthenticationService service){
        this.authenticationService = service;
    }



    @GetMapping("/csrf")
    public ResponseEntity<CsrfToken> csrfToken(CsrfToken token){
        return ResponseEntity.ok(token);
    }


    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody AuthenticationRequest request, HttpServletRequest servletRequest){

        AuthenticationResponse response = this.authenticationService.authenticate(request);

        System.out.println("-----------------------------------------------------------------------------------");
        Cookie[] cookies = servletRequest.getCookies();
        for(Cookie cookie : cookies){
            System.out.println("Cookie received : name =" + cookie.getName() +  "| value =" + cookie.getValue());
        }
        System.out.println("-----------------------------------------------------------------------------------");

        return ResponseEntity.ok(response);

    }


    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refresh(@Valid  @RequestBody RefreshTokenRequest request){

        AuthenticationResponse response = this.authenticationService.refresh(request.getToken());

        return ResponseEntity.ok(response);

    }


    @GetMapping("/details")
    public ResponseEntity<UserDetailsResponse> details(Authentication authentication){

        CrmUserDetails userDetails = (CrmUserDetails)authentication.getPrincipal();

        UserDetailsResponse response = new UserDetailsResponse(userDetails);

        return ResponseEntity.ok(response);
        

    }

    


}
