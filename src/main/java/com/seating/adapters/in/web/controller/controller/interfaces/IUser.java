package com.seating.adapters.in.web.controller.controller.interfaces;

import com.seating.adapters.out.dto.user.UserDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;

public interface IUser {

    @PatchMapping("/edit")
    public ResponseEntity<UserDto> setUserInfo();

    @GetMapping("/profile")
    public ResponseEntity<UserDto> getUser();

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteUser();

    @GetMapping("/login")
    public ResponseEntity<?> login();

}
