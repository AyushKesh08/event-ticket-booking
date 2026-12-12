package com.event.ticket.booking.repos;

import com.event.ticket.booking.entities.EventEntity;
import com.event.ticket.booking.enums.EventCategory;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EventRepo extends JpaRepository<com.event.ticket.booking.entities.EventEntity, Long> {

	Optional<com.event.ticket.booking.entities.EventEntity> findByEventCode(String eventCode);

	boolean existsByEventCode(String eventCode);

	List<EventEntity> findByDateTimeAfter(LocalDateTime dateTime);

	@Query("""
			SELECT e FROM EventEntity e
			WHERE (:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%')))
			AND (:venue IS NULL OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :venue, '%')))
			AND (:category IS NULL OR e.category = :category)
			AND (:startDate IS NULL OR e.dateTime >= :startDate)
			AND (:endDate IS NULL OR e.dateTime <= :endDate)
			AND (:minPrice IS NULL OR e.ticketPrice >= :minPrice)
			AND (:maxPrice IS NULL OR e.ticketPrice <= :maxPrice)
			""")
	List<EventEntity> searchEvents(@Param("name") String name, @Param("venue") String venue,
			@Param("category") EventCategory category, @Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate, @Param("minPrice") BigDecimal minPrice,
			@Param("maxPrice") BigDecimal maxPrice);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT e FROM EventEntity e WHERE e.id = :id")
	Optional<EventEntity> findByIdForUpdate(@Param("id") Long id);

}