package com.seating.ports.in.command;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateOrganizationCommand {
    private String name;
    private String description;
}