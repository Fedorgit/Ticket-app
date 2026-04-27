package com.seating.adapters.in.web.controller.controller.impl;

import com.seating.adapters.in.web.controller.controller.interfaces.IAdmin;
import com.seating.adapters.in.web.dto.UpdateUserRequest;
import com.seating.adapters.out.dto.organization.EditOrganizationRequest;
import com.seating.adapters.out.dto.user.UserDto;
import com.seating.adapters.out.persistence.entity.organization.Organization;
import com.seating.ports.in.command.DeleteUserCommand;
import com.seating.ports.in.command.EditOrganizationCommand;
import com.seating.ports.in.command.UpdateUserCommand;
import com.seating.ports.in.interfaces.*;
import com.seating.ports.in.query.GetAllUsersQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminUserController implements IAdmin {

    private final AdminGetAllUsersUseCase adminGetAllUsersUseCase;
    private final AdminUpdateUserUseCase adminUpdateUserUseCase;
    private final AdminDeleteUserUseCase adminDeleteUserUseCase;
    private final EditOrganizationUseCase editOrganizationUseCase;
    private final DeleteOrganizationUseCase deleteOrganizationUseCase;
    private final DeleteEventUseCase deleteEventUseCase;

    @Override
    public ResponseEntity<Page<UserDto>> getAllUsers(int page, int size) {
        return ResponseEntity.ok(adminGetAllUsersUseCase.getAllUsers(
                GetAllUsersQuery.builder()
                        .page(page)
                        .size(size)
                        .build()
        ));
    }

    @Override
    public ResponseEntity<UserDto> updateUser(String userId, UpdateUserRequest request) {
        return ResponseEntity.ok(adminUpdateUserUseCase.updateUser(
                UpdateUserCommand.builder()
                        .userId(userId)
                        .firstName(request.getFirstName())
                        .lastName(request.getLastName())
                        .birthDay(request.getBirthDay())
                        .phone(request.getPhone())
                        .build()
        ));
    }

    @Override
    public ResponseEntity<Void> deleteUser(String userId) {
        adminDeleteUserUseCase.deleteUser(DeleteUserCommand.builder()
                .userId(userId)
                .build());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Organization> editOrganization(String organizationId, EditOrganizationRequest request) {
        return ResponseEntity.ok(editOrganizationUseCase.editOrganization(
                new EditOrganizationCommand(
                        organizationId,
                        request.getName(),
                        request.getDescription()
                )
        ));
    }

    @Override
    public ResponseEntity<Void> deleteOrganization(String organizationId) {
        deleteOrganizationUseCase.deleteOrganization(organizationId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> deleteEvent(String eventId) {
        deleteEventUseCase.deleteEvent(eventId);
        return ResponseEntity.noContent().build();
    }
}