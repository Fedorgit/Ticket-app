package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.payment.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment,Long> {
}
