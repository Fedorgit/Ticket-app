package com.seating.adapters.out.dto.order;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateOrderDto {
    @NotNull
    private Long eventSeatId;
}