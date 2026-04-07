package com.seating.adapters.out.dto.order;

import com.seating.adapters.out.persistence.entity.order.OrderStatus;
import com.seating.adapters.out.dto.reservation.ReservationDto;
import com.seating.adapters.out.dto.user.UserDto;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class UserOrderDto {
    private UserDto userDto;
    private ReservationDto reservationDto;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String currency;
    private Instant createdAt;
    private Instant expiresAt;
}
