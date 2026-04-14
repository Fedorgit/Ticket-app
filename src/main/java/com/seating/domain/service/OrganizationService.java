package com.seating.domain.service;

import com.seating.adapters.out.persistence.entity.organization.Organization;
import com.seating.adapters.out.persistence.repository.OrganizationRepository;
import com.seating.ports.in.command.CreateOrganizationCommand;
import com.seating.ports.in.command.EditOrganizationCommand;
import com.seating.ports.in.interfaces.CreateOrganizationUseCase;
import com.seating.ports.in.interfaces.DeleteOrganizationUseCase;
import com.seating.ports.in.interfaces.EditOrganizationUseCase;
import com.seating.ports.in.interfaces.GetOrganizationUseCase;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrganizationService
        implements
        CreateOrganizationUseCase,
        GetOrganizationUseCase,
        EditOrganizationUseCase,
        DeleteOrganizationUseCase
{

    private final OrganizationRepository organizationRepository;

    @Override
    @Transactional
    public Organization createOrganization(CreateOrganizationCommand command) {
        Organization organization = new Organization();
        organization.setId(UUID.randomUUID().toString());
        organization.setName(command.getName());
        organization.setDescription(command.getDescription());
        organization.setCreatedAt(Instant.now());

        return organizationRepository.save(organization);
    }


    @Override
    public Organization getOrganization(String id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found with id: " + id));
    }

    @Override
    @Transactional
    public Organization editOrganization(EditOrganizationCommand command) {
        Organization organization = organizationRepository.findById(command.getId())
                .orElseThrow(() -> new EntityNotFoundException("Organization not found with id: " + command.getId()));

        organization.setName(command.getName());
        organization.setDescription(command.getDescription());

        return organizationRepository.save(organization);
    }

    @Override
    @Transactional
    public void deleteOrganization(String id) {
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found with id: " + id));

        organizationRepository.delete(organization);
    }
}