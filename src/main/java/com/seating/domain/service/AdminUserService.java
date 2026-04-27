package com.seating.domain.service;

import com.seating.adapters.out.dto.user.UserDto;
import com.seating.adapters.out.persistence.entity.user.User;
import com.seating.adapters.out.persistence.mapper.UserMapper;
import com.seating.adapters.out.persistence.repository.UserRepository;
import com.seating.ports.in.command.DeleteUserCommand;
import com.seating.ports.in.command.UpdateUserCommand;
import com.seating.ports.in.interfaces.AdminDeleteUserUseCase;
import com.seating.ports.in.interfaces.AdminGetAllUsersUseCase;
import com.seating.ports.in.interfaces.AdminUpdateUserUseCase;
import com.seating.ports.in.query.GetAllUsersQuery;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminUserService implements AdminGetAllUsersUseCase, AdminUpdateUserUseCase, AdminDeleteUserUseCase {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public Page<UserDto> getAllUsers(GetAllUsersQuery query) {
        return userRepository.findAll(PageRequest.of(query.getPage(), query.getSize()))
                .map(userMapper::toDto);
    }

    @Override
    public UserDto updateUser(UpdateUserCommand command) {
        System.err.println(command.getUserId());
        User user = userRepository.findByEmail(command.getUserId())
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