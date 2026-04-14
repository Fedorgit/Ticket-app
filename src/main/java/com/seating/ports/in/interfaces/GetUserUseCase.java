package com.seating.ports.in.interfaces;

import com.seating.adapters.out.dto.user.UserDto;
import com.seating.ports.in.command.GetUserCommand;

public interface GetUserUseCase {
    UserDto getUser(GetUserCommand command);
}