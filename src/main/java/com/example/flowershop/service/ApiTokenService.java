package com.example.flowershop.service;

import com.example.flowershop.api.ApiDtos.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.stream.Collectors;

@Service
public class ApiTokenService {
    private final AuthenticationManager authentication;
    private final JwtEncoder encoder;
    private final String issuer;
    private final long ttlMinutes;

    public ApiTokenService(AuthenticationManager authentication, JwtEncoder encoder,
                           @Value("${app.jwt.issuer:flowershop-api}") String issuer,
                           @Value("${app.jwt.ttl-minutes:30}") long ttlMinutes) {
        if (ttlMinutes < 1 || ttlMinutes > 1440) throw new IllegalArgumentException("Invalid JWT lifetime");
        this.authentication=authentication; this.encoder=encoder; this.issuer=issuer; this.ttlMinutes=ttlMinutes;
    }

    public TokenResponse login(LoginRequest request) {
        var user = authentication.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        var roles = user.getAuthorities().stream().map(a -> a.getAuthority()).collect(Collectors.toSet());
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(issuer).subject(user.getName())
                .issuedAt(now).expiresAt(now.plusSeconds(ttlMinutes*60)).claim("roles",roles).build();
        String token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims))
                .getTokenValue();
        return new TokenResponse(token,"Bearer",ttlMinutes*60,user.getName(),roles);
    }
}
