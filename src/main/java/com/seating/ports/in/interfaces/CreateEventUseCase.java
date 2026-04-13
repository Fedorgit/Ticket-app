package com.seating.ports.in.interfaces;

import com.seating.ports.in.command.CreateEventCommand;

public interface CreateEventUseCase {
    String createEvent(CreateEventCommand command);   // возвращает ID созданного события
}
