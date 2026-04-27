package com.seating.adapters.in.web.controller.controller.interfaces;

import com.seating.adapters.in.web.dto.UpdateUserRequest;
import com.seating.adapters.out.dto.organization.EditOrganizationRequest;
import com.seating.adapters.out.dto.user.UserDto;
//import com.seating.adapters.in.web.request.UpdateUserRequest;
import com.seating.adapters.out.persistence.entity.organization.Organization;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

public interface IAdmin {

    @GetMapping("/admin/users")
    ResponseEntity<Page<UserDto>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    );

    @PatchMapping("/admin/users/{userId}")
    ResponseEntity<UserDto> updateUser(
            @PathVariable String userId,
            @RequestBody UpdateUserRequest request
    );

    @DeleteMapping("/admin/users/{userId}")
    ResponseEntity<Void> deleteUser(@PathVariable String userId);

    @PatchMapping("/admin/organizations/{organizationId}")
    ResponseEntity<Organization> editOrganization(
            @PathVariable String organizationId,
            @RequestBody EditOrganizationRequest request
    );

    @DeleteMapping("/admin/organizations/{organizationId}")
    ResponseEntity<Void> deleteOrganization(@PathVariable String organizationId);

    @DeleteMapping("/admin/events/{eventId}")
    ResponseEntity<Void> deleteEvent(@PathVariable String eventId);
}