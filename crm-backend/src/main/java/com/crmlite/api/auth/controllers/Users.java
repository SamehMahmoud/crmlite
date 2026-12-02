package com.crmlite.api.auth.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crmlite.common.Constant;
import com.crmlite.api.auth.dto.RegistrationRequest;
import com.crmlite.api.auth.dto.RegistrationResponse;
import com.crmlite.api.auth.services.UserService;

import jakarta.validation.Valid;

@RestController()
@RequestMapping(path = Constant.BASE_PATH + "/users")
public class Users {


    private UserService userService;

    @Autowired
    public Users(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody RegistrationRequest request){

        RegistrationResponse response = this.userService.registerUser(request);

        return ResponseEntity.accepted().body(response);

    }



}
