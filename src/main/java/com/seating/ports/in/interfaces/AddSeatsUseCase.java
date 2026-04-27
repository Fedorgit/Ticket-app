package com.seating.ports.in.interfaces;

import com.seating.ports.in.command.AddSeatsCommand;

public interface AddSeatsUseCase {
    void addSeats(AddSeatsCommand command);
}