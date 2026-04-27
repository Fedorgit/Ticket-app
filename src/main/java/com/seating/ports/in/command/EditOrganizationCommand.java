package com.seating.ports.in.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@AllArgsConstructor
public class EditOrganizationCommand {
    private String id;
    private String name;
    private String description;
}