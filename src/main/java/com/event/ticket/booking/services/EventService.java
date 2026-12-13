package com.event.ticket.booking.services;

import com.event.ticket.booking.dtos.EventRequest;
import com.event.ticket.booking.entities.EventEntity;
import com.event.ticket.booking.enums.EventCategory;
import com.event.ticket.booking.repos.BookingRepo;
import com.event.ticket.booking.repos.EventRepo;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

	private final EventRepo eventRepo;
	private final BookingRepo bookingRepo;
	
	public EventService(EventRepo eventRepo, BookingRepo bookingRepo) {
	    this.eventRepo = eventRepo;
	    this.bookingRepo = bookingRepo;
	}

	// Create Event
	public EventEntity createEvent(EventRequest request) {

		if (eventRepo.existsByEventCode(request.getEventCode())) {
			throw new RuntimeException("Event code already exists");
		}

		EventEntity event = new EventEntity();

		event.setEventCode(request.getEventCode());
		event.setName(request.getName());
		event.setVenue(request.getVenue());
		event.setCategory(request.getCategory());
		event.setDateTime(request.getDateTime());
		event.setTicketPrice(request.getTicketPrice());
		event.setAvailableSeats(request.getAvailableSeats());

		return eventRepo.save(event);
	}

	// Update Event
	public EventEntity updateEvent(Long id, EventRequest request) {

		EventEntity event = eventRepo.findById(id).orElseThrow(() -> new RuntimeException("Event not found"));

		if (!event.getEventCode().equals(request.getEventCode())
				&& eventRepo.existsByEventCode(request.getEventCode())) {
			throw new RuntimeException("Event code already exists");
		}

		event.setEventCode(request.getEventCode());
		event.setName(request.getName());
		event.setVenue(request.getVenue());
		event.setCategory(request.getCategory());
		event.setDateTime(request.getDateTime());
		event.setTicketPrice(request.getTicketPrice());
		event.setAvailableSeats(request.getAvailableSeats());

		return eventRepo.save(event);
	}

	// Delete Event
	public void deleteEvent(Long id) {

	    EventEntity event = eventRepo.findById(id)
	            .orElseThrow(() -> new RuntimeException("Event not found"));

	    if (bookingRepo.existsByEventId(id)) {
	        throw new RuntimeException(
	                "Cannot delete event because bookings exist"
	        );
	    }

	    eventRepo.delete(event);
	}

	// Get All Upcoming Events
	public List<EventEntity> getUpcomingEvents() {

		return eventRepo.findByDateTimeAfter(LocalDateTime.now());
	}

	// Get Event By ID
	public EventEntity getEventById(Long id) {

		return eventRepo.findById(id).orElseThrow(() -> new RuntimeException("Event not found"));
	}

	public List<EventEntity> searchEvents(String name, String venue, EventCategory category, LocalDateTime startDate,
			LocalDateTime endDate, BigDecimal minPrice, BigDecimal maxPrice) {

		if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
			throw new RuntimeException("Start date cannot be after end date");
		}

		if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
			throw new RuntimeException("Minimum price cannot exceed maximum price");
		}

		return eventRepo.searchEvents(name, venue, category, startDate, endDate, minPrice, maxPrice);
	}
	
	@Transactional
	public EventEntity addSeats(Long eventId, Integer seats) {

	    if (seats == null || seats < 1) {
	        throw new RuntimeException("Seats must be at least 1");
	    }

	    EventEntity event = eventRepo.findByIdForUpdate(eventId)
	            .orElseThrow(() ->
	                    new RuntimeException("Event not found"));

	    if (event.getAvailableSeats() > Integer.MAX_VALUE - seats) {
	        throw new RuntimeException("Total available seats exceed the maximum limit");
	    }

	    event.setAvailableSeats(event.getAvailableSeats() + seats);

	    return eventRepo.save(event);
	}
}
