package com.event.ticket.booking.controllers;

import com.event.ticket.booking.dtos.AddSeatsRequest;
import com.event.ticket.booking.dtos.EventRequest;
import com.event.ticket.booking.entities.EventEntity;
import com.event.ticket.booking.enums.EventCategory;
import com.event.ticket.booking.services.EventService;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

	private final EventService eventService;

	public EventController(EventService eventService) {
		this.eventService = eventService;
	}

	// Get all upcoming events
	@GetMapping
	public ResponseEntity<List<EventEntity>> getUpcomingEvents() {
		return ResponseEntity.ok(eventService.getUpcomingEvents());
	}

	// Get event by ID
	@GetMapping("/{id}")
	public ResponseEntity<EventEntity> getEventById(@PathVariable Long id) {

		return ResponseEntity.ok(eventService.getEventById(id));
	}

	// Create event (ADMIN only)
	@PostMapping
	public ResponseEntity<EventEntity> createEvent(@Valid @RequestBody EventRequest request) {

		EventEntity event = eventService.createEvent(request);

		return ResponseEntity.status(HttpStatus.CREATED).body(event);
	}

	// Update event (ADMIN only)
	@PutMapping("/{id}")
	public ResponseEntity<EventEntity> updateEvent(@PathVariable Long id, @Valid @RequestBody EventRequest request) {

		return ResponseEntity.ok(eventService.updateEvent(id, request));
	}

	// Delete event (ADMIN only)
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {

		eventService.deleteEvent(id);

		return ResponseEntity.noContent().build();
	}

	@GetMapping("/search")
	public ResponseEntity<List<EventEntity>> searchEvents(

			@RequestParam(required = false) String name,

			@RequestParam(required = false) String venue,

			@RequestParam(required = false) EventCategory category,

			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,

			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,

			@RequestParam(required = false) BigDecimal minPrice,

			@RequestParam(required = false) BigDecimal maxPrice) {

		return ResponseEntity
				.ok(eventService.searchEvents(name, venue, category, startDate, endDate, minPrice, maxPrice));
	}

	@PostMapping("/{id}/add-seats")
	public ResponseEntity<EventEntity> addSeats(@PathVariable Long id, @Valid @RequestBody AddSeatsRequest request) {

		EventEntity event = eventService.addSeats(id, request.getSeats());

		return ResponseEntity.ok(event);
	}

}
