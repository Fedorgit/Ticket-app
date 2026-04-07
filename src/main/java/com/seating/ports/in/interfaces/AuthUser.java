package com.seating.ports.in.interfaces;

import com.seating.security.dto.GoogleLoginRequest;
import com.seating.security.dto.RefreshRequest;
import com.seating.security.dto.TokenResponse;

public interface AuthUser {
    TokenResponse getAccessToken(GoogleLoginRequest googleLoginRequest);
    TokenResponse getRefreshToken(RefreshRequest refreshRequest);
}
