package com.sameh.crm.backend.common;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.sameh.crm.backend.domains.auth.exceptions.TokenValidationException;
import com.sameh.crm.backend.domains.auth.services.AccessTokenService;
import com.sameh.crm.backend.domains.auth.services.CrmUserDetails;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Cookie;

@Component 
public class JwtAuthFilter extends OncePerRequestFilter {


    private AccessTokenService accessTokenService;

    @Autowired 
    public JwtAuthFilter(AccessTokenService accessTokenService){
        this.accessTokenService = accessTokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeaderValue = request.getHeader(HttpHeaders.AUTHORIZATION);
        String token = authHeaderValue != null && authHeaderValue.startsWith("Bearer ")
                ? authHeaderValue.substring(7).trim()
                : cookieValue(request, "crm_access_token");

        if(token == null || token.isBlank()){

            filterChain.doFilter(request, response);

            return;

        }

        try{

            CrmUserDetails userDetails = this.accessTokenService.getUserDetails(token);

            Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails,null, userDetails.getAuthorities());

            SecurityContextHolder.getContext().setAuthentication(authentication);

            filterChain.doFilter(request, response);            

        }catch(TokenValidationException ex){
            ex.printStackTrace();
            SecurityContextHolder.clearContext();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid access token");
        }


    }

    private String cookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie cookie : cookies) if (name.equals(cookie.getName())) return cookie.getValue();
        return null;
    }

}
