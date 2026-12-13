package com.event.ticket.booking.services;

import com.event.ticket.booking.dtos.BookingRequest;
import com.event.ticket.booking.dtos.BookingResponse;
import com.event.ticket.booking.entities.BookingEntity;
import com.event.ticket.booking.entities.EventEntity;
import com.event.ticket.booking.entities.UserEntity;
import com.event.ticket.booking.enums.BookingStatus;
import com.event.ticket.booking.repos.BookingRepo;
import com.event.ticket.booking.repos.EventRepo;
import com.event.ticket.booking.repos.UserRepo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

	private final BookingRepo bookingRepo;
	private final EventRepo eventRepo;
	private final UserRepo userRepo;

	public BookingService(BookingRepo bookingRepo, EventRepo eventRepo, UserRepo userRepo) {
		this.bookingRepo = bookingRepo;
		this.eventRepo = eventRepo;
		this.userRepo = userRepo;
	}

	@Transactional
	public BookingResponse bookTickets(Long userId, BookingRequest request) {

		EventEntity event = eventRepo.findByIdForUpdate(request.getEventId())
				.orElseThrow(() -> new RuntimeException("Event not found"));

		if (!event.getDateTime().isAfter(LocalDateTime.now())) {
			throw new RuntimeException("Cannot book tickets for past events");
		}

		if (request.getTicketCount() == null || request.getTicketCount() < 1) {
			throw new RuntimeException("Ticket count must be at least 1");
		}

		if (request.getTicketCount() > event.getAvailableSeats()) {
			throw new RuntimeException("Not enough seats available");
		}

		UserEntity user = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

		BigDecimal totalPrice = event.getTicketPrice().multiply(BigDecimal.valueOf(request.getTicketCount()));

		event.setAvailableSeats(event.getAvailableSeats() - request.getTicketCount());

		BookingEntity booking = new BookingEntity();
		booking.setUser(user);
		booking.setEvent(event);
		booking.setTicketCount(request.getTicketCount());
		booking.setTotalPrice(totalPrice);
		booking.setBookingTime(LocalDateTime.now());
		booking.setStatus(BookingStatus.CONFIRMED);

		BookingEntity savedBooking = bookingRepo.save(booking);

		return new BookingResponse(savedBooking.getId(), event.getId(), event.getName(), savedBooking.getTicketCount(),
				savedBooking.getTotalPrice(), savedBooking.getBookingTime(), savedBooking.getStatus());
	}

	@Transactional(readOnly = true)
	public List<BookingResponse> getMyBookings(Long userId) {

		return bookingRepo.findByUserId(userId).stream()
				.map(booking -> new BookingResponse(booking.getId(), booking.getEvent().getId(),
						booking.getEvent().getName(), booking.getTicketCount(), booking.getTotalPrice(),
						booking.getBookingTime(), booking.getStatus()))
				.toList();
	}

	@Transactional
	public void cancelBooking(Long bookingId, Long userId) {

		BookingEntity booking = bookingRepo.findByIdForUpdate(bookingId)
				.orElseThrow(() -> new RuntimeException("Booking not found"));

		if (!booking.getUser().getId().equals(userId)) {
			throw new RuntimeException("You cannot cancel another user's booking");
		}

		if (booking.getStatus() == BookingStatus.CANCELLED) {
			throw new RuntimeException("Booking is already cancelled");
		}

		EventEntity event = eventRepo.findByIdForUpdate(booking.getEvent().getId())
				.orElseThrow(() -> new RuntimeException("Event not found"));

		if (!event.getDateTime().isAfter(LocalDateTime.now())) {
			throw new RuntimeException("Cannot cancel booking after event has started");
		}
		
		if (event.getAvailableSeats() > Integer.MAX_VALUE - booking.getTicketCount()) {
		    throw new RuntimeException("Available seats exceed the maximum limit");
		}

		event.setAvailableSeats(event.getAvailableSeats() + booking.getTicketCount());

		booking.setStatus(BookingStatus.CANCELLED);

		eventRepo.save(event);
		bookingRepo.save(booking);
	}

}
