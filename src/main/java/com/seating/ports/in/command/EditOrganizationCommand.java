package com.seating.ports.in.command;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EditOrganizationCommand {
    private String id;
    private String name;
    private String description;
}