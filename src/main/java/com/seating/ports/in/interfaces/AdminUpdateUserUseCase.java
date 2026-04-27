package com.seating.ports.in.interfaces;

import com.seating.adapters.out.dto.user.UserDto;
import com.seating.ports.in.command.UpdateUserCommand;

public interface AdminUpdateUserUseCase {
    UserDto updateUser(UpdateUserCommand command);
}