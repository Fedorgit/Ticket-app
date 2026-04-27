package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.organization.OrganizationUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganizationUserRepository extends JpaRepository<OrganizationUser, Long> {
    Optional<OrganizationUser> findByUserId(String id);

    Optional<OrganizationUser> findByOrganizationId(String organizationId);
}
