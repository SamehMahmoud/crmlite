package com.crmlite.api.lead.services;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;




@Service
public class FormTokenService {

    @Value(value = "${jwt.forms.secret}")
    private String secret;


    public String generate(String formId, Instant expiry){
        
        Instant now = Instant.now();

        JwtBuilder builder = Jwts.builder();

        builder.subject(formId);

        builder.id(formId);

        builder.issuedAt(Date.from(now));

        builder.expiration(Date.from(expiry));

        SecretKey secretKey = getSecretKey();

        builder.signWith(secretKey);

        String jwtString = builder.compact();

        return jwtString;        
    }

    public String extractFormId(String token){
        try{

            Claims claims = Jwts.parser().verifyWith(getSecretKey()).build().parseSignedClaims(token).getPayload();

            String formId = claims.getId();

            return formId;

        }catch(JwtException ex){
            throw new IllegalArgumentException("Couldn't extract form ID due to token parse error", ex);
        }        
    }

    protected SecretKey getSecretKey(){
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

}
