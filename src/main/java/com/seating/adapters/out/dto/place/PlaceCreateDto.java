package com.seating.adapters.out.dto.place;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PlaceCreateDto {
    @NotBlank
    @Size(max = 200) private String name;
    @NotBlank @Size(max = 100) private String city;
    @NotBlank @Size(max = 100) private String street;
    @Size(max = 20)            private String building;
    @NotBlank @Size(max = 255) private String schemaRef;
}
