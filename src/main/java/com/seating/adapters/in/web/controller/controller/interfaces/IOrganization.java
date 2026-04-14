package com.seating.adapters.in.web.controller.controller.interfaces;

import com.seating.adapters.out.dto.organization.OrganizationDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

public interface IOrganization {

    @PostMapping("/create")
    public ResponseEntity<OrganizationDto> createOrganization(
            @RequestBody OrganizationDto organizationDto);

    @GetMapping("/profile")
    public ResponseEntity<OrganizationDto> getOrganization(
            @PathVariable String id
    );

    @PatchMapping("/edit/{id}")
    public ResponseEntity<OrganizationDto> editOrganization(
            @PathVariable String id,
            @RequestBody OrganizationDto organizationDto
    );

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteOrganization(@PathVariable String id);
}
