package com.sameh.crm.backend.common;

import java.io.IOException;
import java.util.Collections;

import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CsrfDebugFilter extends OncePerRequestFilter {

    private final CookieCsrfTokenRepository repo;
    public CsrfDebugFilter(CookieCsrfTokenRepository repo) { this.repo = repo; }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String uri = req.getRequestURI();
        if (uri.endsWith("/auth/login") || uri.endsWith("/auth/csrf")) {
            System.out.println("[" + uri + "] raw Cookie header = " + req.getHeader("Cookie"));
            System.out.println("  X-XSRF-TOKEN header(s)  = "
                + Collections.list(req.getHeaders("X-XSRF-TOKEN")));
            CsrfToken loaded = repo.loadToken(req);
            System.out.println("  repo.loadToken()        = "
                + (loaded == null ? "null" : loaded.getToken()));
        }
        chain.doFilter(req, res);
    }

}
