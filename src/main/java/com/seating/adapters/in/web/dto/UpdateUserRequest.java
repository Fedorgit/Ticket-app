package com.seating.adapters.in.web.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateUserRequest {
    private String firstName;
    private String lastName;
    private LocalDate birthDay;
    private String phone;
    private String email;
}