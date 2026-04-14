package com.seating.adapters.in.web.controller.controller.interfaces;

import com.seating.adapters.in.web.dto.UpdateUserRequest;
import com.seating.adapters.out.dto.user.UserDto;
import com.seating.security.dto.GoogleLoginRequest;
import com.seating.security.dto.RefreshRequest;
import com.seating.security.dto.TokenResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

public interface IUser {

    @PatchMapping("/edit")
    public ResponseEntity<UserDto> setUserInfo(@RequestBody UpdateUserRequest request,@AuthenticationPrincipal Jwt jwt);

    @GetMapping("/profile")
    public ResponseEntity<UserDto> getUser(@AuthenticationPrincipal Jwt jwt);

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteUser();

    @PostMapping("/login")
    public TokenResponse loginWithGoogle(@RequestBody GoogleLoginRequest request);

    @PostMapping("/refresh")
    public TokenResponse refresh(@RequestBody RefreshRequest request);


}
