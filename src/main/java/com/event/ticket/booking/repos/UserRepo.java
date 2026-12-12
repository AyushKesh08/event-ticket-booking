package com.event.ticket.booking.repos;

import com.event.ticket.booking.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepo extends JpaRepository<com.event.ticket.booking.entities.UserEntity, Long> {

    Optional<com.event.ticket.booking.entities.UserEntity> findByEmail(String email);

    boolean existsByEmail(String email);
}