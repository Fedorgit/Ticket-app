package com.seating.adapters.in.web.controller.controller.impl;

import com.seating.adapters.in.web.controller.controller.interfaces.IOrganization;
import com.seating.adapters.out.dto.organization.OrganizationDto;
import com.seating.adapters.out.persistence.entity.organization.Organization;
import com.seating.ports.in.command.CreateOrganizationCommand;
import com.seating.ports.in.command.EditOrganizationCommand;
import com.seating.ports.in.interfaces.CreateOrganizationUseCase;
import com.seating.ports.in.interfaces.DeleteOrganizationUseCase;
import com.seating.ports.in.interfaces.EditOrganizationUseCase;
import com.seating.ports.in.interfaces.GetOrganizationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/organization")
public class OrganizationController implements IOrganization {

    private final CreateOrganizationUseCase createOrganizationUseCase;
    private final GetOrganizationUseCase getOrganizationUseCase;
    private final EditOrganizationUseCase editOrganizationUseCase;
    private final DeleteOrganizationUseCase deleteOrganizationUseCase;

    @Override
    @PreAuthorize("hasAllAuthorities({'ORGANIZER','ADMIN'})")
    public ResponseEntity<OrganizationDto> createOrganization(@RequestBody OrganizationDto organizationDto,
                                                              @AuthenticationPrincipal Jwt jwt) {
        CreateOrganizationCommand command = new CreateOrganizationCommand(
                organizationDto.getName(),
                organizationDto.getDescription()
        );

        Organization organization = createOrganizationUseCase.createOrganization(command, jwt.getSubject());

        OrganizationDto responseDto = new OrganizationDto();
        responseDto.setName(organization.getName());
        responseDto.setDescription(organization.getDescription());

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @Override
    public ResponseEntity<Organization> getOrganization( @AuthenticationPrincipal Jwt jwt) {
        Organization organization = getOrganizationUseCase.getOrganization(jwt.getSubject());

        OrganizationDto responseDto = new OrganizationDto();
        responseDto.setName(organization.getName());
        responseDto.setDescription(organization.getDescription());

        return ResponseEntity.ok(organization);
    }

    @Override
    @PreAuthorize("hasAllAuthorities({'ORGANIZER','ADMIN'})")
    public ResponseEntity<OrganizationDto> editOrganization(@PathVariable String id,
                                                            @RequestBody OrganizationDto organizationDto) {
        EditOrganizationCommand command = new EditOrganizationCommand(
                id,
                organizationDto.getName(),
                organizationDto.getDescription()
        );

        Organization organization = editOrganizationUseCase.editOrganization(command);

        OrganizationDto responseDto = new OrganizationDto();
        responseDto.setName(organization.getName());
        responseDto.setDescription(organization.getDescription());

        return ResponseEntity.ok(responseDto);
    }

    @Override
    @PreAuthorize("hasAllAuthorities({'ORGANIZER','ADMIN'})")
    public ResponseEntity<?> deleteOrganization(@PathVariable String id) {
        deleteOrganizationUseCase.deleteOrganization(id);
        return ResponseEntity.noContent().build();
    }
}
