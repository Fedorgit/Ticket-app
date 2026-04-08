package com.seating.security.jwt;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.seating.adapters.out.persistence.entity.user.Role;
import com.seating.adapters.out.persistence.entity.user.RoleConstants;
import com.seating.adapters.out.persistence.entity.user.User;
import com.seating.adapters.out.persistence.repository.RoleRepository;
import com.seating.adapters.out.persistence.repository.UserRepository;
import com.seating.security.GoogleIdTokenService;
import com.seating.security.dto.GoogleLoginRequest;
import com.seating.security.dto.RefreshRequest;
import com.seating.security.dto.TokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtDecoder jwtDecoder;
    private final GoogleIdTokenService googleIdTokenService;
    private final JwtEncoder jwtEncoder;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    private String generateAccessToken(User user) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("ticketApp")
                .issuedAt(now)
                .expiresAt(now.plus(15, ChronoUnit.MINUTES))
                .subject(user.getId())
                .claim("email", user.getEmail() != null ? user.getEmail() : "")
                .claim("role", user.getRole().getName())
                .build();

        JwsHeader headers = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        return jwtEncoder.encode(JwtEncoderParameters.from(headers, claims)).getTokenValue();
    }

    private String generateRefreshToken(User user) {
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
        User user = userRepository.findById(googleSub)
                .orElseGet(() -> createGuestUser(googleSub, email, name));

        String accessToken = generateAccessToken(user);
        String refreshToken = generateRefreshToken(user);

        return new TokenResponse(accessToken, refreshToken);
    }

    private User createGuestUser(String googleSub, String email, String name) {
        Role guestRole = roleRepository.findByName(RoleConstants.GUEST.name())
                .orElseThrow(() -> new IllegalStateException("Role GUEST not found in database"));

        User user = new User();
        user.setId(googleSub);
        user.setEmail(email);
        user.setFirstName(name != null ? name : "name");
        user.setLastName("last");
        user.setBirthDay(LocalDate.now());
        user.setRole(guestRole);
        user.setCreatedAt(Instant.now());

        return userRepository.save(user);
    }

    public TokenResponse getRefreshToken(RefreshRequest request) {
        Jwt jwt = jwtDecoder.decode(request.refreshToken());

        String type = jwt.getClaimAsString("type");
        if (!"refresh".equals(type)) {
            throw new BadCredentialsException("Invalid token type");
        }

        String userId = jwt.getSubject();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        String newAccessToken = generateAccessToken(user);
        String newRefreshToken = generateRefreshToken(user);

        return new TokenResponse(newAccessToken, newRefreshToken);
    }
}
