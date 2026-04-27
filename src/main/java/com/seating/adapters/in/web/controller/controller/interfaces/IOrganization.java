package com.seating.adapters.in.web.controller.controller.interfaces;

import com.seating.adapters.out.dto.organization.OrganizationDto;
import com.seating.adapters.out.persistence.entity.organization.Organization;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

public interface IOrganization {

    @PostMapping("/create")
    public ResponseEntity<OrganizationDto> createOrganization(
            @RequestBody OrganizationDto organizationDto,
            @AuthenticationPrincipal Jwt jwt);

    @GetMapping("/profile")
    public ResponseEntity<Organization> getOrganization(
            @AuthenticationPrincipal Jwt jwt
    );

    @PatchMapping("/edit/{id}")
    public ResponseEntity<OrganizationDto> editOrganization(
            @PathVariable String id,
            @RequestBody OrganizationDto organizationDto
    );

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteOrganization(@PathVariable String id);
}
