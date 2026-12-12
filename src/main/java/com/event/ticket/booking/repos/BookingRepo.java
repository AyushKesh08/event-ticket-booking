package com.event.ticket.booking.repos;

import com.event.ticket.booking.entities.BookingEntity;
import com.event.ticket.booking.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepo extends JpaRepository<com.event.ticket.booking.entities.BookingEntity, Long> {

    List<com.event.ticket.booking.entities.BookingEntity> findByUserId(Long userId);

    List<BookingEntity> findByEventId(Long eventId);

    List<BookingEntity> findByUserIdAndStatus(Long userId, BookingStatus status);
}