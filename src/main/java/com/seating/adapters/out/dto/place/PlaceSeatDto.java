package com.seating.adapters.out.dto.place;

import com.seating.adapters.out.persistence.entity.place.SeatCategory;
import lombok.Data;

@Data
public class PlaceSeatDto {
    private PlaceDto placeDto;
    private SeatCategory category;
    private String section;
    private String rowNumber;
    private String seatNumber;
}
