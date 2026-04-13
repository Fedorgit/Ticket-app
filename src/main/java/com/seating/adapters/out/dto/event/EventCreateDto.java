package com.seating.adapters.out.dto.event;

import com.seating.adapters.out.dto.organization.OrganizationDto;
import com.seating.adapters.out.dto.organization.OrganizationNameDto;
import com.seating.adapters.out.dto.place.PlaceCreateDto;
import com.seating.adapters.out.dto.place.PlaceDto;
import com.seating.adapters.out.dto.user.UserDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;

@Data
public class EventCreateDto {

    @NotBlank
    @Size(max = 100)
    private String name;

    private String organizationId;

    @Size(max = 255)
    private String imageRef;

    @NotNull
    private Instant beginDate;

    @NotNull
    private Instant endDate;

    private Instant salesStart;
    private Instant salesEnd;

    @NotBlank
    private String status;               // "sales_open" | "sales_closed" | "cancelled" | "sold_out"

    @NotNull
    @Valid
    private PlaceCreateDto place;
}
