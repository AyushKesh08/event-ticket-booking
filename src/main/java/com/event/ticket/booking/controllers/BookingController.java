
package com.event.ticket.booking.controllers;

import com.event.ticket.booking.dtos.BookingRequest;
import com.event.ticket.booking.dtos.BookingResponse;
import com.event.ticket.booking.entities.UserEntity;
import com.event.ticket.booking.repos.UserRepo;
import com.event.ticket.booking.services.BookingService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class BookingController {

	private final BookingService bookingService;
	private final UserRepo userRepo;

	public BookingController(BookingService bookingService, UserRepo userRepo) {
		this.bookingService = bookingService;
		this.userRepo = userRepo;
	}

	@PostMapping("/{eventId}/book")
	public ResponseEntity<BookingResponse> bookTickets(@PathVariable Long eventId,
			@Valid @RequestBody BookingRequest request, Authentication authentication) {

		String email = authentication.getName();

		UserEntity user = userRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

		request.setEventId(eventId);

		BookingResponse response = bookingService.bookTickets(user.getId(), request);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/me")
	public ResponseEntity<List<BookingResponse>> getMyBookings(Authentication authentication) {

		String email = authentication.getName();

		UserEntity user = userRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

		return ResponseEntity.ok(bookingService.getMyBookings(user.getId()));
	}

	@PutMapping("/{bookingId}/cancel")
	public ResponseEntity<String> cancelBooking(@PathVariable Long bookingId, Authentication authentication) {

		String email = authentication.getName();

		UserEntity user = userRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

		bookingService.cancelBooking(bookingId, user.getId());

		return ResponseEntity.ok("Booking cancelled successfully");
	}

}
