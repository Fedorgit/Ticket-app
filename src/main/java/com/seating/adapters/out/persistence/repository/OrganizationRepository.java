package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.organization.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationRepository extends JpaRepository<Organization, String> {
}
