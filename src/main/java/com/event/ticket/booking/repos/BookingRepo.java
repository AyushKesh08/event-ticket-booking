
package com.event.ticket.booking.repos;

import com.event.ticket.booking.entities.BookingEntity;
import com.event.ticket.booking.enums.BookingStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepo extends JpaRepository<BookingEntity, Long> {

    List<BookingEntity> findByUserId(Long userId);

    List<BookingEntity> findByEventId(Long eventId);

    List<BookingEntity> findByUserIdAndStatus(
            Long userId, BookingStatus status
    );

    @Query(value = "SELECT * FROM bookings WHERE id = :id FOR UPDATE", nativeQuery = true)
    Optional<BookingEntity> findByIdForUpdate(@Param("id") Long id);

    boolean existsByEventId(Long eventId);

}
