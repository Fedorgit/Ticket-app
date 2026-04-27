package com.seating.ports.in.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
@AllArgsConstructor
public class ChooseRoleCommand {
    private final String userId;
    private final String roleName; // "USER" или "ORGANIZER"
}