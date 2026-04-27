package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);

    Optional<User> findByBirthDay(LocalDate birthDay);
}
