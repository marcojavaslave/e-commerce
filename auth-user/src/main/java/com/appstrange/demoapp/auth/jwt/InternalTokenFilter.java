package com.appstrange.demoapp.auth.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(1)
public class InternalTokenFilter extends OncePerRequestFilter {

    @Value("${internal.api.token}")
    private String internalToken;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws
            ServletException,
            IOException
    {
        // Legge l'header
        String internalHeader = request.getHeader("X-Internal-Token");
        String authHeader = request.getHeader("Authorization");

        // Applica il filtro solo per path /internal/...
        if (request.getRequestURI().startsWith("/internal/")) {
            // Consente token tecnico oppure JWT (Authorization header)
            boolean isInternal = internalHeader != null && internalHeader.equals(internalToken);
            boolean isJwtPresent = authHeader != null && authHeader.startsWith("Bearer ");
            if (!isInternal && !isJwtPresent) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token interno o JWT mancante/non valido");
                return;
            }
        }

        filterChain.doFilter(request, response); // continua la catena
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Questo dice: "filtra solo i path /internal/**"
        return !request.getRequestURI().startsWith("/internal/");
    }
}
