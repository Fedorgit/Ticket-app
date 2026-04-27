package com.seating.adapters.in.web.controller.controller.impl;

import com.seating.adapters.in.web.controller.controller.interfaces.IUser;
import com.seating.adapters.in.web.dto.ChooseRoleRequest;
import com.seating.adapters.in.web.dto.UpdateUserRequest;
import com.seating.adapters.out.dto.user.UserDto;
import com.seating.ports.in.command.ChooseRoleCommand;
import com.seating.ports.in.command.DeleteUserCommand;
import com.seating.ports.in.command.GetUserCommand;
import com.seating.ports.in.command.UpdateUserCommand;
import com.seating.ports.in.interfaces.*;
import com.seating.security.dto.GoogleLoginRequest;
import com.seating.security.dto.RefreshRequest;
import com.seating.security.dto.TokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController implements IUser {

    private final AuthUser authUser;
    private final GetUserUseCase getUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final ChooseRoleUseCase chooseRoleUseCase;

    @Override
    public TokenResponse loginWithGoogle(@RequestBody GoogleLoginRequest request) {
        return authUser.getAccessToken(request);
    }

    @Override
    public TokenResponse refresh(@RequestBody RefreshRequest request) {
        return authUser.getRefreshToken(request);
    }

    @Override
    public ResponseEntity<UserDto> setUserInfo(@RequestBody UpdateUserRequest request,@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        UpdateUserCommand command = new UpdateUserCommand(
                userId,
                request.getFirstName(),
                request.getLastName(),
                request.getBirthDay(),
                request.getPhone()
//                jwt.getClaim("email")
        );

        return ResponseEntity.ok(updateUserUseCase.updateUser(command));
    }

    @Override
    public ResponseEntity<UserDto> getUser(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        GetUserCommand command = new GetUserCommand(userId);
        return ResponseEntity.ok(getUserUseCase.getUser(command));
    }

    @Override
    public ResponseEntity<?> deleteUser() {
        String userId = (String) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        deleteUserUseCase.deleteUser(new DeleteUserCommand(userId));
        return ResponseEntity.noContent().build();
    }


    @PatchMapping("/guest")
    @PreAuthorize("hasAuthority('GUEST')")
    public ResponseEntity<UserDto> chooseRole(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody ChooseRoleRequest request) {
        return ResponseEntity.ok(chooseRoleUseCase.chooseRole(
                ChooseRoleCommand.builder()
                        .userId(jwt.getSubject())
                        .roleName(request.getRoleName())
                        .build()
        ));
    }
}
