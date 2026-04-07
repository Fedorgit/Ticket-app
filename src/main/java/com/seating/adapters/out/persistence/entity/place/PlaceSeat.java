package com.seating.adapters.out.persistence.entity.place;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "place_seat")
public class PlaceSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private SeatCategory category;

    @Size(max = 50)
    @Column(name = "section", length = 50)
    private String section;

    @Size(max = 10)
    @Column(name = "row_number", length = 10)
    private String rowNumber;

    @Size(max = 10)
    @Column(name = "seat_number", length = 10)
    private String seatNumber;

}