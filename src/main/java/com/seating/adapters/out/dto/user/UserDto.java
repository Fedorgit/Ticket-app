package com.seating.adapters.out.dto.user;

import com.seating.adapters.out.persistence.entity.user.Role;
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
    private Role role;
    private Instant createdAt;

}
