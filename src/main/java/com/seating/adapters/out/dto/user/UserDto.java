package com.seating.adapters.out.dto.user;

import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

@Data
public class UserDto {
    private String firstName;
    private String lastName;
    private LocalDate birthDay;
    private String email;
    private String phone;

}
