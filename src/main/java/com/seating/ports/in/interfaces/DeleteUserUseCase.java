package com.seating.ports.in.interfaces;

import com.seating.ports.in.command.DeleteUserCommand;

public interface DeleteUserUseCase {
    void deleteUser(DeleteUserCommand command);
}