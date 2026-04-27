package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.place.PlaceSeat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaceSeatRepository extends JpaRepository<PlaceSeat,Integer> {
}
