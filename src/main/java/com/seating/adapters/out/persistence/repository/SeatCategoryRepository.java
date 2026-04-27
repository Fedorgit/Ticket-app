package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.place.SeatCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SeatCategoryRepository extends JpaRepository<SeatCategory, Integer> {
    Optional<SeatCategory> findByName(String name);
}
