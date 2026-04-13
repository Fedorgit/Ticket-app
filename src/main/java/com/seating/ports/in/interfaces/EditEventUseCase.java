package com.seating.ports.in.interfaces;


import com.seating.ports.in.command.EditEventCommand;

public interface EditEventUseCase {
    void editEvent(EditEventCommand command);
}
