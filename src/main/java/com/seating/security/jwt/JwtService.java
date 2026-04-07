package com.seating.security.jwt;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.seating.adapters.out.persistence.entity.user.User;
import com.seating.security.GoogleIdTokenService;
import com.seating.security.dto.GoogleLoginRequest;
import com.seating.security.dto.RefreshRequest;
import com.seating.security.dto.TokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtDecoder jwtDecoder;

    private final GoogleIdTokenService googleIdTokenService;

    private final JwtEncoder jwtEncoder;


    private String generateAccessToken(User user) {
        Instant now = Instant.now();

//        Role role = user.getRole();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("ticketApp")
                .issuedAt(now)
                .expiresAt(now.plus(15, ChronoUnit.MINUTES))
                .subject(user.getId())
                .claim("email", user.getEmail() != null ? user.getEmail() : "")
//                .claim("roles", role.getName())
                .build();

        JwsHeader headers = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        return jwtEncoder.encode(JwtEncoderParameters.from(headers, claims)).getTokenValue();
    }

    private String generateRefreshToken(User user){
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("ticketApp")
                .issuedAt(now)
                .expiresAt(now.plus(7, ChronoUnit.DAYS))
                .subject(user.getId())
                .claim("type", "refresh")
                .build();
        JwsHeader headers = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        return jwtEncoder.encode(JwtEncoderParameters.from(headers, claims)).getTokenValue();

    }

    public TokenResponse loginWithGoogle(GoogleLoginRequest request) {
        GoogleIdToken.Payload payload = googleIdTokenService.verify(request.idToken());

        String googleSub = payload.getSubject();
        String email = payload.getEmail();
        String name = (String) payload.get("name");

        User user = new User();
        user.setId(googleSub);
        user.setEmail(email);
        user.setFirstName(name);

        String accessToken = generateAccessToken(user);
        String refreshToken = generateRefreshToken(user);

        return new TokenResponse(accessToken, refreshToken);
    }

    public TokenResponse getRefreshToken(@RequestBody RefreshRequest request) {
        Jwt jwt = jwtDecoder.decode(request.refreshToken());

        String type = jwt.getClaimAsString("type");
        if (!"refresh".equals(type)) {
            throw new BadCredentialsException("Invalid token type");
        }

        User user = new User();
        user.setId(jwt.getSubject());
        user.setEmail(jwt.getClaimAsString("email") != null ? jwt.getClaimAsString("email") : "");

        String newAccessToken = generateAccessToken(user);
        String newRefreshToken = generateRefreshToken(user);

        return new TokenResponse(newAccessToken, newRefreshToken);
    }
}
