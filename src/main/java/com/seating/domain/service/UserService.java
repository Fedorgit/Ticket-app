package com.seating.domain.service;

import com.seating.ports.in.interfaces.AuthUser;
import com.seating.security.dto.GoogleLoginRequest;
import com.seating.security.dto.RefreshRequest;
import com.seating.security.dto.TokenResponse;
import com.seating.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserService implements AuthUser {

    private final JwtService jwtService;


    @Override
    public TokenResponse getAccessToken(GoogleLoginRequest googleLoginRequest) {
        return jwtService.loginWithGoogle(googleLoginRequest);
    }

    @Override
    public TokenResponse getRefreshToken(RefreshRequest refreshRequest) {
        return jwtService.getRefreshToken(refreshRequest);
    }
}
