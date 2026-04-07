package com.seating.adapters.out.dto.reservation;



import com.seating.adapters.out.persistence.entity.reservation.ReservationStatus;
import com.seating.adapters.out.dto.event.EventSeatDto;
import com.seating.adapters.out.dto.user.UserDto;
import lombok.Data;

import java.time.Instant;

@Data
public class ReservationDto {
    private UserDto userDto;
    private EventSeatDto eventSeat;
    private ReservationStatus status;
    private Instant createdAt;
    private Instant expiresAt;

}
