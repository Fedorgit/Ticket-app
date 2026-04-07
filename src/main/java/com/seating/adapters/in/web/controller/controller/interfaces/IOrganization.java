package com.seating.adapters.in.web.controller.controller.interfaces;

import com.seating.adapters.out.dto.organization.OrganizationDto;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;

public interface IOrganization {

    @PostMapping("/create")
    public ResponseEntity<OrganizationDto> createOrganization(
            @RequestBody OrganizationDto organizationDto);

    @GetMapping("/profile")
    public ResponseEntity<OrganizationDto> getOrganization();

    @PatchMapping("/edit")
    public ResponseEntity<OrganizationDto> editOrganization();

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteOrganization();
}
