package com.sameh.crm.backend.services;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service 
public class AccessTokenService {


    @Value(value = "${jwt.access.secret}")
    private String secret;

    @Value(value = "${jwt.access.expiration}")
    private long expirationHours;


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


}
