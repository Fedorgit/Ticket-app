package com.seating.adapters.out.dto.organization;

import lombok.Data;

import java.time.Instant;

@Data
public class OrganizationDto {
    private String name;
    private String description;
    private Instant createdAt;

}
