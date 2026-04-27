package com.seating.adapters.out.persistence.repository;

import aj.org.objectweb.asm.commons.Remapper;
import com.seating.adapters.out.persistence.entity.order.UserOrder;
import com.seating.adapters.out.persistence.entity.ticket.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserOrderRepository extends JpaRepository<UserOrder, Long> {
    @Query("""
    SELECT o FROM UserOrder o
    JOIN FETCH o.status
    JOIN FETCH o.reservation r
    JOIN FETCH r.eventSeat es
    JOIN FETCH es.event e
    JOIN FETCH es.seat s
    WHERE o.user.id = :userId
    """)
    Page<UserOrder> findByUserIdWithDetails(@Param("userId") String userId, Pageable pageable);

    Optional<UserOrder> findByUserId(String userId);
}
