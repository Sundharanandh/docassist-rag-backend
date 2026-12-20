package com.example.docassist_ai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class SecurityConfig {

    public static final String ISSUER = "docassist-local";

    public static final String AUDIENCE = "docassist-api";

    // 1. Create JWT signing key

    @Bean
    public SecretKey jwtKey(@Value("${DOCASSIST_JWT_SECRET}") String secret) {

        byte[] bytes = Base64.getDecoder().decode(secret);

        if (bytes.length != 32) {
            throw new IllegalArgumentException("JWT secret must contain 32 random bytes");
        }

        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    // 2. Configure authentication

    @Bean
    public AuthenticationManager authenticationManager(@Value("${DOCASSIST_HASH_A}") String hashA, @Value("${DOCASSIST_HASH_B}") String hashB) {


        var userDetailsService = new InMemoryUserDetailsManager(

                User.withUsername("user-101").password(hashA).roles("USER").build(),

                User.withUsername("user-102").password(hashB).roles("USER").build());

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(new BCryptPasswordEncoder(12));

        System.out.println("Hash A length: " + hashA.length());

        System.out.println("Hash B length: " + hashB.length());

        System.out.println("Hash A format valid: "
                + hashA.startsWith("$2a$"));

        System.out.println("Hash B format valid: "
                + hashB.startsWith("$2a$"));

        return new ProviderManager(provider);
    }

    // 3. Generate JWT

    @Bean
    public JwtEncoder jwtEncoder(SecretKey key) {

        return NimbusJwtEncoder.withSecretKey(key).algorithm(MacAlgorithm.HS256).build();
    }

    // 4. Validate JWT

    @Bean
    public JwtDecoder jwtDecoder(SecretKey key) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();

        OAuth2TokenValidator<Jwt> claimsValidator = jwt -> {

            boolean valid = jwt.getAudience() != null && jwt.getAudience().contains(AUDIENCE) && jwt.getExpiresAt() != null && jwt.getIssuedAt() != null && ("user-101".equals(jwt.getSubject()) || "user-102".equals(jwt.getSubject()));

            if (valid) {
                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        };

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(ISSUER), claimsValidator));

        return decoder;
    }

    // 5. Secure APIs

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtDecoder jwtDecoder) throws Exception {

        return http

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/auth/me", "/api/documents").authenticated()

                        .requestMatchers(HttpMethod.DELETE, "/api/documents/*").authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/documents/upload", "/api/search", "/api/rag/ask", "/api/advisor-rag/ask", "/api/modular-rag/ask", "/api/modular-rag/stream").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/conversations/*/open", "/api/conversations/*/new").authenticated()
                        .anyRequest().denyAll())

                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.decoder(jwtDecoder)))

                .build();
    }
}