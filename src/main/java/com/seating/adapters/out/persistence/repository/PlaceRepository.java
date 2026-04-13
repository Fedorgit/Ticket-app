package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.place.Place;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaceRepository extends JpaRepository<Place,Integer> {
}
