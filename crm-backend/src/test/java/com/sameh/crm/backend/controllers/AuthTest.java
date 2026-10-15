package com.sameh.crm.backend.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.sameh.crm.backend.domains.auth.controllers.Auth;
import com.sameh.crm.backend.domains.auth.dto.AuthenticationRequest;
import com.sameh.crm.backend.domains.auth.dto.AuthenticationResponse;
import com.sameh.crm.backend.domains.auth.services.AuthenticationService;

@WebMvcTest (Auth.class)
public class AuthTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean 
    private AuthenticationService authenticationService;
    
    @Test 
    void shouldLoginSuccessfully() throws Exception{
        
        AuthenticationRequest request = new AuthenticationRequest();
        request.setUsernameOrEmail("sameh");
        request.setPassword("password@@@dasdasd");

        AuthenticationResponse response = new AuthenticationResponse("access-token-000", "refresh-token-000");
        when(authenticationService.authenticate(any(AuthenticationRequest.class))).thenReturn(response);

        String jsonResponse = """ 

        {
            "usernameOrEmail" : "sameh",
            "password": "password@@@dasdasd"
        }
                
                """;

        mockMvc.perform(
         post("/auth/login").contentType("application/json").content(jsonResponse))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.accessToken").value("access-token-000"))
        .andExpect(jsonPath("$.refreshToken").value("refresh-token-000"));

        verify(authenticationService).authenticate(any(AuthenticationRequest.class));
    }

    @Test
    void shouldRejectBlankCredentials() throws Exception {

        String requestJson = """
                {
                    "usernameOrEmail": "",
                    "password": ""
                }
                """;

        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
        )
        .andExpect(status().isBadRequest());
    }    

}
