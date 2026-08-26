package com.projectmanagement.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Spring Security configuration for the Project Management Service.
 *
 * <p>Security rules:
 * <ul>
 *   <li>{@code GET /health} — publicly accessible (no authentication required)</li>
 *   <li>{@code /api/**}    — requires a valid JWT bearer token</li>
 *   <li>All other requests are denied by default</li>
 * </ul>
 *
 * <p>The service is stateless: no HTTP session is created or used.
 * CSRF protection is disabled because the API is consumed by machine clients
 * that authenticate via bearer tokens.
 *
 * <p>JWT tokens are validated using a symmetric HMAC-SHA256 secret key
 * configured via the {@code JWT_SECRET} environment variable.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * The symmetric secret used to validate incoming JWT bearer tokens.
     * Injected from {@code spring.security.oauth2.resourceserver.jwt.secret}
     * which is backed by the {@code JWT_SECRET} environment variable.
     */
    @Value("${spring.security.oauth2.resourceserver.jwt.secret}")
    private String jwtSecret;

    /**
     * Configures the main {@link SecurityFilterChain}.
     *
     * @param http the {@link HttpSecurity} builder provided by Spring Security
     * @return the built {@link SecurityFilterChain}
     * @throws Exception if the configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — not needed for stateless REST APIs
            .csrf(AbstractHttpConfigurer::disable)

            // Stateless session management — no HttpSession will be created
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Authorization rules
            .authorizeHttpRequests(auth -> auth
                // Health probe is public
                .requestMatchers(HttpMethod.GET, "/health").permitAll()
                // All API endpoints require authentication
                .requestMatchers("/api/**").authenticated()
                // Deny everything else
                .anyRequest().denyAll())

            // Use OAuth2 resource server with symmetric JWT bearer tokens
            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt -> jwt.decoder(jwtDecoder())));

        return http.build();
    }

    /**
     * Creates a {@link JwtDecoder} that validates tokens signed with the
     * configured HMAC-SHA256 symmetric secret.
     *
     * @return a configured {@link NimbusJwtDecoder}
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        SecretKey secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(secretKey).build();
    }
}
