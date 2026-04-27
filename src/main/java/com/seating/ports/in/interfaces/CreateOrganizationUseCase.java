package com.seating.ports.in.interfaces;

import com.seating.ports.in.command.CreateOrganizationCommand;
import com.seating.adapters.out.persistence.entity.organization.Organization;

public interface CreateOrganizationUseCase {
    Organization createOrganization(CreateOrganizationCommand command, String userId);
}