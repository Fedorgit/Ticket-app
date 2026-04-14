package com.seating.ports.in.interfaces;

import com.seating.adapters.out.persistence.entity.organization.Organization;

public interface GetOrganizationUseCase {
    Organization getOrganization(String id);
}