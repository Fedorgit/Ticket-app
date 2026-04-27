package com.seating.adapters.in.web.controller.controller.impl;

import com.seating.adapters.out.dto.order.CreateOrderDto;
import com.seating.adapters.out.dto.order.OrderHistoryDto;
import com.seating.ports.in.command.CancelOrderCommand;
import com.seating.ports.in.command.CreateOrderCommand;
import com.seating.ports.in.interfaces.CancelOrderUseCase;
import com.seating.ports.in.interfaces.CreateOrderUseCase;
import com.seating.ports.in.interfaces.GetOrderHistoryUseCase;
import com.seating.ports.in.query.OrderHistoryQuery;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/order")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final GetOrderHistoryUseCase getOrderHistoryUseCase;

    @PostMapping("/create")
    public ResponseEntity<Map<String, Long>> createOrder(
            @RequestBody @Valid CreateOrderDto dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long orderId = createOrderUseCase.createOrder(
                new CreateOrderCommand(jwt.getSubject(), dto.getEventSeatId()));

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(orderId).toUri();

        return ResponseEntity.created(location).body(Map.of("orderId", orderId));
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> cancelOrder(
            @PathVariable Long orderId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        cancelOrderUseCase.cancelOrder(new CancelOrderCommand(orderId, jwt.getSubject()));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/history")
    public ResponseEntity<Page<OrderHistoryDto>> getOrderHistory(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Page<OrderHistoryDto> result = getOrderHistoryUseCase.getOrderHistory(
                OrderHistoryQuery.builder()
                        .userId(jwt.getSubject())
                        .page(page)
                        .size(size)
                        .build());

        return ResponseEntity.ok(result);
    }
}