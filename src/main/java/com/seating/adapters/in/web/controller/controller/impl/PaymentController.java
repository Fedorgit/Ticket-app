package com.seating.adapters.in.web.controller.controller.impl;

import com.seating.adapters.out.dto.payment.ProcessPaymentDto;
import com.seating.ports.in.command.ProcessPaymentCommand;
import com.seating.ports.in.interfaces.ProcessPaymentUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/payment")
@PreAuthorize("hasRole('USER')")
public class PaymentController {

    private final ProcessPaymentUseCase processPaymentUseCase;

    @PostMapping("/process")
    public ResponseEntity<Map<String, String>> processPayment(
            @RequestBody @Valid ProcessPaymentDto dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        String ticketId = processPaymentUseCase.processPayment(new ProcessPaymentCommand(
                dto.getOrderId(),
                jwt.getSubject(),
                dto.getAmount(),
                dto.getCurrency(),
                dto.getProvider(),
                dto.getProviderRef()
        ));

        return ResponseEntity.ok(Map.of("ticketId", ticketId));
    }
}