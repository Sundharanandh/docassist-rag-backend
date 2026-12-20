package com.example.docassist_ai.controller;

import com.example.docassist_ai.config.SecurityConfig;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;

    private final JwtEncoder jwtEncoder;

    public AuthController(AuthenticationManager authenticationManager, JwtEncoder jwtEncoder) {

        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
    }

    public record LoginRequest(String username, String password) {
    }

    public record LoginResponse(String accessToken, String tokenType, long expiresIn) {
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {

        if (request.username() == null || request.password() == null || request.password().getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BadCredentialsException("Invalid credentials");
        }

        // 1. Authenticate username and password

        Authentication authentication = authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));

        // 2. Prepare JWT claims

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(SecurityConfig.ISSUER).subject(authentication.getName()).audience(List.of(SecurityConfig.AUDIENCE)).issuedAt(now).expiresAt(now.plusSeconds(900)).id(UUID.randomUUID().toString()).build();

        // 3. Prepare JWT header

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        // 4. Generate signed JWT

        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        // 5. Return token

        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new LoginResponse(token, "Bearer", 900));
    }

    @GetMapping("/me")
    public Map<String, Object> currentUser(Authentication authentication) {

        return Map.of("userId", authentication.getName(), "authenticated", true);
    }
}