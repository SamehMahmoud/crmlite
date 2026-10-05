package com.sameh.crm.backend.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.sameh.crm.backend.entities.RefreshToken;
import com.sameh.crm.backend.entities.User;
import com.sameh.crm.backend.repositories.RefreshTokenRepository;
import com.sameh.crm.backend.services.exceptions.RefreshTokenValidationException;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service 
public class RefreshTokenService {


    @Value(value = "${jwt.refresh.expiration}")
    private long expirationHourse;

    @Value(value="${jwt.refresh.secret}")
    private String secret;

    private RefreshTokenRepository refreshTokenRepository;

    private CrmUserDetailsService userDetailsService;

    @Autowired
    public RefreshTokenService(RefreshTokenRepository repository, CrmUserDetailsService service){
        this.refreshTokenRepository = repository;
        this.userDetailsService = service;
    }

    public String generate(CrmUserDetails user){

        Instant currentDate = Instant.now();
        
        Instant expirationInstant = currentDate.plus(expirationHourse, ChronoUnit.HOURS);

        String uuid = UUID.randomUUID().toString(); // refresh token identifier.

        JwtBuilder builder = Jwts.builder();

        String userId = user.getId();
        
        builder.subject(userId);
        
        builder.issuedAt(Date.from(currentDate));

        builder.expiration(Date.from(expirationInstant));

        SecretKey key = getSecretKey();

        builder.signWith(key);

        builder.id(uuid);

        String jwtToken = builder.compact();

        String tokenHash = hashToken(jwtToken);

        RefreshToken refreshToken = new RefreshToken(userId, tokenHash, expirationInstant, currentDate, null);
        
        refreshToken.setId(uuid);

        this.refreshTokenRepository.save(refreshToken);

        return jwtToken;

    }


    protected SecretKey getSecretKey(){
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    protected String hashToken(String token){
        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        }catch(NoSuchAlgorithmException ex){
            throw new IllegalStateException("Exception while hashing a token",ex);
        }

    }

    public void revoke(String token){

        RefreshToken refreshToken = getTokenEntity(token);

        if(refreshToken.getRevokedAt() != null){
            throw new RefreshTokenValidationException("Invalid refresh token", "Refresh token already revoked at " + refreshToken.getRevokedAt().toString());
        }
        
        Instant revocationTime = Instant.now();

        int updateCount = this.refreshTokenRepository.revokeIfActive(refreshToken.getId(), revocationTime);

        if(updateCount == 0)
            throw new RefreshTokenValidationException("Invalid refresh token", "Token already revoked");

        refreshToken.setRevokedAt(revocationTime); // Keep the JPA entity state synchronized with the DB
    }


    public CrmUserDetails validate(String token){

        Claims claims = null;

        try{
            claims = Jwts.parser().verifyWith(getSecretKey()).build().parseSignedClaims(token).getPayload();
        }catch(Exception ex){
            throw new RefreshTokenValidationException("Invalid refresh token" , "Exception thrown while parsing the token", ex);
        }
        
        RefreshToken existingToken = getTokenEntity(token);

        String tokenId = claims.getId();
        if(!tokenId.equals(existingToken.getId()))
            throw new RefreshTokenValidationException("Invalid refresh token", "Token id (jti) does not match entity.getId()");
        

        String tokenUserId = claims.getSubject();
        if(!tokenUserId.equals(existingToken.getUserId()))
            throw new RefreshTokenValidationException("Invalid refresh token", "Token subject does not match entity.getUserId()");

        
        if(existingToken.getRevokedAt() != null){
            String actualMessage = "Entity token is revoked at :" + existingToken.getRevokedAt().toString();
            throw new RefreshTokenValidationException("Invalid refresh token", actualMessage);
        }

        CrmUserDetails userDetails = this.userDetailsService.findByUserId(tokenUserId); // This will fire UserNotFoundException if no match found.

        if(!userDetails.isEnabled())
            throw new RefreshTokenValidationException("User is SUSPENDED !", "UserDetails.isEnabled = false");

        return userDetails;

    }

    protected RefreshToken getTokenEntity(String token){
        
       String hash = hashToken(token);

       Optional<RefreshToken> tokenOptional = this.refreshTokenRepository.findByTokenHash(hash);

       RefreshToken existingToken = tokenOptional.orElseThrow(
        ()-> new RefreshTokenValidationException("Wrong refresh token",
            "Couldn't locate the entity using token hash") 
       );

       return existingToken;

    }

    


}
