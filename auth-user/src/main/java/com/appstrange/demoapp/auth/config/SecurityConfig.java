package com.appstrange.demoapp.auth.config;

import com.appstrange.demoapp.auth.jwt.AuthEntryPointJwt;
import com.appstrange.demoapp.auth.jwt.AuthTokenFilter;
import com.appstrange.demoapp.auth.jwt.InternalTokenFilter;
import com.appstrange.demoapp.auth.jwt.JwtUtils;
import com.appstrange.demoapp.auth.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.crypto.spec.SecretKeySpec;

@Configuration
public class SecurityConfig {
    private final UserDetailsServiceImpl userDetailsService;
    private final AuthEntryPointJwt unauthorizedHandler;
    private final JwtUtils jwtUtils;
    private final InternalTokenFilter internalTokenFilter;

    @Value("${auth.jwtSecret}")
    private String jwtSecret;

    public SecurityConfig(
            UserDetailsServiceImpl userDetailsService,
            AuthEntryPointJwt unauthorizedHandler,
            JwtUtils jwtUtils,
            InternalTokenFilter internalTokenFilter
    ) {
        this.userDetailsService = userDetailsService;
        this.unauthorizedHandler = unauthorizedHandler;
        this.jwtUtils = jwtUtils;
        this.internalTokenFilter = internalTokenFilter;
    }

    // 👉 Configura come Spring deve autenticare gli utenti (con UserDetailsServiceImpl + password encoder)
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();

        authProvider.setUserDetailsService(userDetailsService); // carica utenti dal DB
        authProvider.setPasswordEncoder(passwordEncoder());     // confronta password con BCrypt

        return authProvider;
    }

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter(
                jwtUtils,
                userDetailsService
        );
    }

    // Espone AuthenticationManager come bean (serve nel service per login)
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder builder =
                http.getSharedObject(AuthenticationManagerBuilder.class);
        builder.authenticationProvider(authenticationProvider());
        return builder.build();
    }

    // Encoder delle password: usa BCrypt (hash sicuro)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Configurazione della catena di sicurezza HTTP
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Disabilitiamo CSRF: non serve in REST API con JWT
                .csrf(csrf -> csrf.disable())

                // Disable CORS (or configure if needed)
                .cors(cors -> cors.disable())

                // Gestione globale delle richieste non autorizzate (es. token mancante)
                .exceptionHandling(
                        ex -> ex.authenticationEntryPoint(unauthorizedHandler)
                )

                // Disattiviamo le sessioni: vogliamo una REST API stateless
                .sessionManagement(
                        sess -> sess.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // Definizione delle regole di accesso per gli endpoint
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/api/auth/**"
                        ).permitAll() // login e registrazione sono aperti
                        .anyRequest().authenticated()            // tutto il resto richiede autenticazione
                ).oauth2ResourceServer(
                        oauth2 -> oauth2.jwt(Customizer.withDefaults())
                );

        // Usiamo il nostro provider personalizzato per la gestione dell’autenticazione
        http.authenticationProvider(authenticationProvider());

        // Inseriamo il filtro JWT PRIMA del filtro predefinito di Spring Security
        http.addFilterBefore(internalTokenFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(
                new SecretKeySpec(jwtSecret.getBytes(), "HMACSHA256")).build();
    }
}
