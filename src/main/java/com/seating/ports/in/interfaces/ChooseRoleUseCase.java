package com.seating.ports.in.interfaces;

import com.seating.adapters.out.dto.user.UserDto;
import com.seating.ports.in.command.ChooseRoleCommand;

public interface ChooseRoleUseCase {
    UserDto chooseRole(ChooseRoleCommand command);
}