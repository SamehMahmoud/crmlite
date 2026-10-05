package com.sameh.crm.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sameh.crm.backend.models.AuthenticationRequest;
import com.sameh.crm.backend.models.AuthenticationResponse;
import com.sameh.crm.backend.models.RefreshTokenRequest;
import com.sameh.crm.backend.services.AuthenticationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class Auth {



    private AuthenticationService authenticationService;


    @Autowired 
    public Auth(AuthenticationService service){
        this.authenticationService = service;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody AuthenticationRequest request){

        AuthenticationResponse response = this.authenticationService.authenticate(request);

        return ResponseEntity.ok(response);

    }


    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refresh(@Valid  @RequestBody RefreshTokenRequest request){

        AuthenticationResponse response = this.authenticationService.refresh(request.getToken());

        return ResponseEntity.ok(response);

    }

    


}
