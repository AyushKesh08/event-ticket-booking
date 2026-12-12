package com.event.ticket.booking.repos;

import com.event.ticket.booking.entities.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EventRepo extends JpaRepository<com.event.ticket.booking.entities.EventEntity, Long> {

    Optional<com.event.ticket.booking.entities.EventEntity> findByEventCode(String eventCode);

    boolean existsByEventCode(String eventCode);
}