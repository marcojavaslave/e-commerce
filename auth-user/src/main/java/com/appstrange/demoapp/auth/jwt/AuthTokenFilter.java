package com.appstrange.demoapp.auth.jwt;

import com.appstrange.demoapp.auth.service.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(2)
public class AuthTokenFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;

    public AuthTokenFilter(
            JwtUtils jwtUtils,
            UserDetailsServiceImpl userDetailsService
    ) {
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
    }

    // Metodo principale che viene eseguito su ogni request HTTP.
    // Spring lo chiama automaticamente quando passa attraverso la catena dei filtri.
    @Override
    public void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        // commentando lascia che le eccezioni escano e arrivino al GlobalExceptionHandler
        try {
            // Chiama parseJwt() per leggere il token JWT dal campo Authorization dell'header HTTP.
            String jwt = parseJwt(request);
            // verifica se il token esiste ed è un token valido
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                // estrae l'username codificato nel token (nel claim sub)
                String username = jwtUtils.getUsernameFromToken(jwt);
                // Carica i dettagli completi dell’utente dal DB, inclusi i ruoli.
                // Spring ha bisogno di un oggetto UserDetails per l’autenticazione.
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (AuthenticationException ex) {
            // Permetti a Spring Security di gestirla tramite AuthenticationEntryPoint
            System.out.println("Authentication error: " + ex.getMessage());
            throw ex;
        } catch (RuntimeException rex) {
            // propaga l'eccezione lasciandola andare
            throw rex;
        }
        filterChain.doFilter(request, response);
    }

    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        if(headerAuth != null && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }
        return null;
    }
}
