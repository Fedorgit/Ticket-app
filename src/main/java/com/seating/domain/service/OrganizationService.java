package com.seating.domain.service;

import com.seating.adapters.out.persistence.entity.organization.Organization;
import com.seating.adapters.out.persistence.entity.organization.OrganizationUser;
import com.seating.adapters.out.persistence.repository.OrganizationRepository;
import com.seating.adapters.out.persistence.repository.OrganizationUserRepository;
import com.seating.adapters.out.persistence.repository.UserRepository;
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
import java.util.List;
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
    private final OrganizationUserRepository organizationUserRepository;
    private final UserRepository userRepository;
    @Override
    @Transactional
    public Organization createOrganization(CreateOrganizationCommand command, String userId) {
        Organization organization = new Organization();
        organization.setId(UUID.randomUUID().toString());
        organization.setName(command.getName());
        organization.setDescription(command.getDescription());
        organization.setCreatedAt(Instant.now());

        OrganizationUser organizationUser = new OrganizationUser();
        organizationUser.setOrganization(organization);
        organizationUser.setUser(userRepository.findById(userId).orElseThrow());
        organizationRepository.save(organization);
        organizationUserRepository.save(organizationUser);

        return organization;
    }


    @Override
    public Organization getOrganization(String id) {
        OrganizationUser list = organizationUserRepository.findByUserId(id).
                orElseThrow(()->new EntityNotFoundException("No organizations"));

        return organizationRepository.findById(list.getOrganization().getId())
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
        organizationUserRepository.delete(organizationUserRepository.findByOrganizationId(id).
                orElseThrow(() -> new EntityNotFoundException("Organization not found with id: " + id)));
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found with id: " + id));

        organizationRepository.delete(organization);
    }
}