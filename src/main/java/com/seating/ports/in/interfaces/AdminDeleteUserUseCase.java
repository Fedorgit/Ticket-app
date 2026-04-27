package com.seating.ports.in.interfaces;

import com.seating.ports.in.command.DeleteUserCommand;

public interface AdminDeleteUserUseCase {
    void deleteUser(DeleteUserCommand command);
}