package com.sameh.crm.backend.common;

import java.util.Base64;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@EnableMethodSecurity
@Configuration
public class SecurityConfigs {


    
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity security, JwtAuthFilter authFilter){
        security.authorizeHttpRequests(
                auth-> auth.requestMatchers("/users", "/auth/login","/auth/refresh").permitAll().anyRequest().authenticated()
        );
        security.addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class);
        security.csrf(csrf-> csrf.disable());
        return security.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)throws Exception{
        return configuration.getAuthenticationManager();
    }

    
    
    @Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
    @Bean(name = "password_rest_token_generator")
    public TokenGenerator passwordTokenGenerator(@Value (value="${password.reset.token.secret}") String key){
        return new TokenGenerator(decodeKey(key, "password reset"));
    }

    @Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
    @Bean(name = "invitation_token_generator")
    public TokenGenerator inivitationTokenGenerator(@Value (value="${org.membership.invitation.token.secret}") String key){
        return new TokenGenerator(decodeKey(key, "invitations"));
    }

    @Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
    @Bean(name = "verification_mail_token_generator")
    public TokenGenerator verificationMailTokenGenerator(@Value (value="${email.vierfication.token.secret}") String key){
        return new TokenGenerator(decodeKey(key, "verification mail"));
    }
 
    private byte[] decodeKey(String key, String purpose){
        if(key == null || key.isBlank()){
            throw new IllegalArgumentException("Invalid encoded key for ('" + purpose + "'')");
        }
        byte[] keyData = Base64.getDecoder().decode(key);
        return keyData;
    }


}
