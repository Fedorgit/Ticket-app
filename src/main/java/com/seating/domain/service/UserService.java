package com.seating.domain.service;

import com.seating.adapters.out.dto.user.UserDto;
import com.seating.adapters.out.persistence.entity.user.User;
import com.seating.adapters.out.persistence.mapper.UserMapper;
import com.seating.adapters.out.persistence.repository.UserRepository;
import com.seating.ports.in.command.DeleteUserCommand;
import com.seating.ports.in.command.GetUserCommand;
import com.seating.ports.in.command.UpdateUserCommand;
import com.seating.ports.in.interfaces.AuthUser;
import com.seating.ports.in.interfaces.DeleteUserUseCase;
import com.seating.ports.in.interfaces.GetUserUseCase;
import com.seating.ports.in.interfaces.UpdateUserUseCase;
import com.seating.security.dto.GoogleLoginRequest;
import com.seating.security.dto.RefreshRequest;
import com.seating.security.dto.TokenResponse;
import com.seating.security.jwt.JwtService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService implements AuthUser, GetUserUseCase, UpdateUserUseCase, DeleteUserUseCase {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public TokenResponse getAccessToken(GoogleLoginRequest googleLoginRequest) {
        return jwtService.loginWithGoogle(googleLoginRequest);
    }

    @Override
    public TokenResponse getRefreshToken(RefreshRequest refreshRequest) {
        return jwtService.getRefreshToken(refreshRequest);
    }

    @Override
    public UserDto getUser(GetUserCommand command) {
        User user = userRepository.findById(command.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + command.getUserId()));
        return userMapper.toDto(user);
    }

    @Override
    public UserDto updateUser(UpdateUserCommand command) {
        User user = userRepository.findById(command.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + command.getUserId()));

        if (command.getFirstName() != null) user.setFirstName(command.getFirstName());
        if (command.getLastName() != null) user.setLastName(command.getLastName());
        if (command.getBirthDay() != null) user.setBirthDay(command.getBirthDay());
        if (command.getPhone() != null) user.setPhone(command.getPhone());

        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public void deleteUser(DeleteUserCommand command) {
        if (!userRepository.existsById(command.getUserId())) {
            throw new EntityNotFoundException("User not found: " + command.getUserId());
        }
        userRepository.deleteById(command.getUserId());
    }
}
