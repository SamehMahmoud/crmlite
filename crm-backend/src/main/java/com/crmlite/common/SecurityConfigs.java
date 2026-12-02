package com.crmlite.common;

import java.util.Base64;
import java.util.List;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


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
                auth-> auth.requestMatchers(
                        Constant.BASE_PATH + "/users",
                        Constant.BASE_PATH + "/auth/login",
                        Constant.BASE_PATH + "/auth/refresh",
                        Constant.BASE_PATH + "/auth/csrf"
                ).permitAll()
                .requestMatchers(HttpMethod.GET, Constant.FORM_PATH + "{form-id}").permitAll()
                .requestMatchers(HttpMethod.POST, Constant.FORM_PATH + "{form-id}").permitAll()
                .requestMatchers(HttpMethod.GET, "/css/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/favicon.svg").permitAll()
                .anyRequest().authenticated()
        );
        security.cors(cors -> {});
        security.addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class);
        
        
        
        CookieCsrfTokenRepository csrfTokens = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfTokens.setCookiePath("/");
        csrfTokens.setCookieCustomizer(
            customizer-> {
                customizer.secure(false);
                //customizer.domain("crmlite");
                customizer.sameSite("Lax");
        });
        
        security.csrf(csrf -> csrf
                .csrfTokenRepository(csrfTokens)
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()));        
        

        security.addFilterBefore(new CsrfDebugFilter(csrfTokens), CsrfFilter.class);        
    
        return security.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins}") String[] allowedOrigins) {
        
        CorsConfiguration configuration = new CorsConfiguration();
        
        configuration.setAllowedOrigins(List.of(allowedOrigins));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Content-Type", "Authorization", "X-Requested-With", "x-xsrf-token", "x-csrf-token"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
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
