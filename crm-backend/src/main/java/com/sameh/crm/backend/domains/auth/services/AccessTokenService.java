package com.sameh.crm.backend.domains.auth.services;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.sameh.crm.backend.domains.auth.exceptions.TokenValidationException;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service 
public class AccessTokenService {


    @Value(value = "${jwt.access.secret}")
    private String secret;

    @Value(value = "${jwt.access.expiration}")
    private long expirationHours;

    private CrmUserDetailsService userDetailsService;

    
    @Autowired
    public AccessTokenService(CrmUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    public String generate(CrmUserDetails userDetails){

        Instant now = Instant.now();

        Instant expirationInstant = now.plus(expirationHours , ChronoUnit.HOURS);

        JwtBuilder builder = Jwts.builder();

        builder.subject(userDetails.getId());

        String uuid = UUID.randomUUID().toString();

        builder.id(uuid);

        builder.issuedAt(Date.from(now));

        builder.expiration(Date.from(expirationInstant));

        SecretKey secretKey = getSecretKey();

        builder.signWith(secretKey);

        String jwtString = builder.compact();

        return jwtString;


    }

    protected SecretKey getSecretKey(){
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String validate(String token){
        try{

            Claims claims = Jwts.parser().verifyWith(getSecretKey()).build().parseSignedClaims(token).getPayload();

            String userId = claims.getSubject();

            return userId;

        }catch(JwtException ex){
            throw new TokenValidationException("Invalid access token " , "Exception occured while validating access token", ex);
        }
    }

    public CrmUserDetails getUserDetails(String token){
        String userId = validate(token);
        return this.userDetailsService.findByUserId(userId);
    }


}
