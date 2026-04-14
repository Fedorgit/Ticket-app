package com.seating.ports.in.interfaces;

import com.seating.adapters.out.persistence.entity.organization.Organization;
import com.seating.ports.in.command.EditOrganizationCommand;

public interface EditOrganizationUseCase {
    Organization editOrganization(EditOrganizationCommand command);
}