package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.order.OrderStatus;
import com.seating.adapters.out.persistence.entity.reservation.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderStatusRepository extends JpaRepository<OrderStatus, Long> {
    Optional<OrderStatus> findByName(String name);

}
