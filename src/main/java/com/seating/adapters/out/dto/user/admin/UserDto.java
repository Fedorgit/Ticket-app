package com.seating.adapters.out.dto.user.admin;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;

@Builder
@Getter
public class UserDto {
    private final String id;
    private final String firstName;
    private final String lastName;
    private final LocalDate birthDay;
    private final String email;
    private final String phone;
    private final String role;
    private final Instant createdAt;
}
