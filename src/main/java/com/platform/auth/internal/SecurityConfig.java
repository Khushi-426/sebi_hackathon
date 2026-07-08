package com.platform.auth.internal;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Platform security policy: stateless (opaque bearer tokens, no server-side HTTP session),
 * Argon2id password hashing, method security enabled for {@code @PreAuthorize} RBAC checks.
 */
@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(AuthProperties.class)
class SecurityConfig {

    /**
     * Argon2id with Spring Security's vetted parameters. Requires BouncyCastle on the classpath.
     * These parameters are a security decision — changing them is a reviewed change.
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, com.platform.auth.api.AuthService authService)
            throws Exception {
        // Constructed inline (not a @Component) so Spring Boot does not also auto-register it as a
        // plain servlet filter — it must run only inside the Security filter chain.
        BearerAuthFilter bearerAuthFilter = new BearerAuthFilter(authService);
        http
                .csrf(csrf -> csrf.disable()) // stateless bearer API, no cookies to protect
                .cors(cors -> {
                })
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/login").permitAll()
                        .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(bearerAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
