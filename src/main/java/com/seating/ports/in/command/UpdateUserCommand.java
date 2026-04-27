package com.seating.ports.in.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDate;

@Builder
@Getter
@AllArgsConstructor
@Data
public class UpdateUserCommand {
    private final String userId;
    private final String firstName;
    private final String lastName;
    private final LocalDate birthDay;
    private final String phone;
//    private final String email;
}