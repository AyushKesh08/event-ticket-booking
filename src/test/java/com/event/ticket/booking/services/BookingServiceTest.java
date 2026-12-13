package com.event.ticket.booking.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.event.ticket.booking.dtos.BookingRequest;
import com.event.ticket.booking.dtos.BookingResponse;
import com.event.ticket.booking.entities.BookingEntity;
import com.event.ticket.booking.entities.EventEntity;
import com.event.ticket.booking.entities.UserEntity;
import com.event.ticket.booking.enums.BookingStatus;
import com.event.ticket.booking.repos.BookingRepo;
import com.event.ticket.booking.repos.EventRepo;
import com.event.ticket.booking.repos.UserRepo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepo bookingRepo;

    @Mock
    private EventRepo eventRepo;

    @Mock
    private UserRepo userRepo;

    @InjectMocks
    private BookingService bookingService;

    // 1. Insufficient seats

    @Test
    void shouldRejectBookingWhenSeatsAreInsufficient() {

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setAvailableSeats(2);
        event.setDateTime(LocalDateTime.now().plusDays(5));

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        BookingRequest request = new BookingRequest();
        request.setEventId(1L);
        request.setTicketCount(5);

        assertThrows(RuntimeException.class,
                () -> bookingService.bookTickets(1L, request));

        verify(bookingRepo, never()).save(any());
    }

    // 2. Zero tickets

    @Test
    void shouldRejectBookingWhenTicketCountIsZero() {

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setAvailableSeats(100);
        event.setDateTime(LocalDateTime.now().plusDays(5));

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        BookingRequest request = new BookingRequest();
        request.setEventId(1L);
        request.setTicketCount(0);

        assertThrows(RuntimeException.class,
                () -> bookingService.bookTickets(1L, request));

        verify(bookingRepo, never()).save(any());
    }

    // 3. Past event booking

    @Test
    void shouldRejectBookingForPastEvent() {

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setAvailableSeats(100);
        event.setDateTime(LocalDateTime.now().minusDays(1));

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        BookingRequest request = new BookingRequest();
        request.setEventId(1L);
        request.setTicketCount(2);

        assertThrows(RuntimeException.class,
                () -> bookingService.bookTickets(1L, request));

        verify(bookingRepo, never()).save(any());
    }

    // 4. Successful booking

    @Test
    void shouldBookTicketsSuccessfully() {

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setName("Live Music Concert");
        event.setAvailableSeats(100);
        event.setTicketPrice(new BigDecimal("500"));
        event.setDateTime(LocalDateTime.now().plusDays(5));

        UserEntity user = new UserEntity();
        user.setId(1L);

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        when(userRepo.findById(1L))
                .thenReturn(Optional.of(user));

        when(bookingRepo.save(any(BookingEntity.class)))
                .thenAnswer(invocation -> {
                    BookingEntity booking = invocation.getArgument(0);
                    booking.setId(1L);
                    return booking;
                });

        BookingRequest request = new BookingRequest();
        request.setEventId(1L);
        request.setTicketCount(2);

        BookingResponse response =
                bookingService.bookTickets(1L, request);

        assertEquals(1000.00, response.getTotalPrice().doubleValue());
        assertEquals(98, event.getAvailableSeats());
        assertEquals(BookingStatus.CONFIRMED, response.getStatus());

        verify(bookingRepo, times(1)).save(any(BookingEntity.class));
    }

    // 5. Successful cancellation

    @Test
    void shouldCancelBookingSuccessfully() {

        UserEntity user = new UserEntity();
        user.setId(1L);

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setAvailableSeats(98);
        event.setDateTime(LocalDateTime.now().plusDays(5));

        BookingEntity booking = new BookingEntity();
        booking.setId(1L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTicketCount(2);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(booking));

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        bookingService.cancelBooking(1L, 1L);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(100, event.getAvailableSeats());

        verify(eventRepo).save(event);
        verify(bookingRepo).save(booking);
    }

    // 6. Already cancelled booking

    @Test
    void shouldRejectAlreadyCancelledBooking() {

        BookingEntity booking = new BookingEntity();
        booking.setId(1L);
        booking.setStatus(BookingStatus.CANCELLED);

        when(bookingRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(booking));

        assertThrows(RuntimeException.class,
                () -> bookingService.cancelBooking(1L, 1L));

        verify(eventRepo, never()).findByIdForUpdate(anyLong());
        verify(eventRepo, never()).save(any());
        verify(bookingRepo, never()).save(any());
    }

    // 7. Cancellation by another user

    @Test
    void shouldRejectCancellationByAnotherUser() {

        UserEntity bookingOwner = new UserEntity();
        bookingOwner.setId(1L);

        BookingEntity booking = new BookingEntity();
        booking.setId(1L);
        booking.setUser(bookingOwner);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(booking));

        assertThrows(RuntimeException.class,
                () -> bookingService.cancelBooking(1L, 2L));

        verify(eventRepo, never()).findByIdForUpdate(anyLong());
        verify(eventRepo, never()).save(any());
        verify(bookingRepo, never()).save(any());
    }

    // 8. Cancellation after event starts

    @Test
    void shouldRejectCancellationAfterEventStarts() {

        UserEntity user = new UserEntity();
        user.setId(1L);

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setAvailableSeats(98);
        event.setDateTime(LocalDateTime.now().minusDays(1));

        BookingEntity booking = new BookingEntity();
        booking.setId(1L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTicketCount(2);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(booking));

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        assertThrows(RuntimeException.class,
                () -> bookingService.cancelBooking(1L, 1L));

        verify(eventRepo, never()).save(any());
        verify(bookingRepo, never()).save(any());
    }

    // 9. Event does not exist

    @Test
    void shouldRejectBookingWhenEventDoesNotExist() {

        when(eventRepo.findByIdForUpdate(999L))
                .thenReturn(Optional.empty());

        BookingRequest request = new BookingRequest();
        request.setEventId(999L);
        request.setTicketCount(2);

        assertThrows(RuntimeException.class,
                () -> bookingService.bookTickets(1L, request));

        verify(userRepo, never()).findById(anyLong());
        verify(bookingRepo, never()).save(any());
    }

    // 10. User does not exist

    @Test
    void shouldRejectBookingWhenUserDoesNotExist() {

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setAvailableSeats(100);
        event.setDateTime(LocalDateTime.now().plusDays(5));

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        when(userRepo.findById(999L))
                .thenReturn(Optional.empty());

        BookingRequest request = new BookingRequest();
        request.setEventId(1L);
        request.setTicketCount(2);

        assertThrows(RuntimeException.class,
                () -> bookingService.bookTickets(999L, request));

        verify(bookingRepo, never()).save(any());
    }

    // 11. Booking does not exist during cancellation

    @Test
    void shouldRejectCancellationWhenBookingDoesNotExist() {

        when(bookingRepo.findByIdForUpdate(999L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> bookingService.cancelBooking(999L, 1L));

        verify(eventRepo, never()).findByIdForUpdate(anyLong());
        verify(eventRepo, never()).save(any());
        verify(bookingRepo, never()).save(any());
    }

    // 12. Event does not exist during cancellation

    @Test
    void shouldRejectCancellationWhenEventDoesNotExist() {

        UserEntity user = new UserEntity();
        user.setId(1L);

        EventEntity event = new EventEntity();
        event.setId(999L);

        BookingEntity booking = new BookingEntity();
        booking.setId(1L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTicketCount(2);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(booking));

        when(eventRepo.findByIdForUpdate(999L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> bookingService.cancelBooking(1L, 1L));

        verify(eventRepo, never()).save(any());
        verify(bookingRepo, never()).save(any());
    }

    // 13. Integer overflow during cancellation

    @Test
    void shouldRejectCancellationWhenSeatsExceedIntegerLimit() {

        UserEntity user = new UserEntity();
        user.setId(1L);

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setAvailableSeats(Integer.MAX_VALUE - 1);
        event.setDateTime(LocalDateTime.now().plusDays(5));

        BookingEntity booking = new BookingEntity();
        booking.setId(1L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTicketCount(5);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(booking));

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingService.cancelBooking(1L, 1L)
        );

        assertEquals(
                "Available seats exceed the maximum limit",
                exception.getMessage()
        );

        verify(eventRepo, never()).save(any());
        verify(bookingRepo, never()).save(any());
    }

    // 14. Get user's bookings

    @Test
    void shouldReturnMyBookingsSuccessfully() {

        UserEntity user = new UserEntity();
        user.setId(1L);

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setName("Live Music Concert");

        BookingEntity booking = new BookingEntity();
        booking.setId(1L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTicketCount(2);
        booking.setTotalPrice(new BigDecimal("1000.00"));
        booking.setBookingTime(LocalDateTime.now());
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepo.findByUserId(1L))
                .thenReturn(List.of(booking));

        List<BookingResponse> response =
                bookingService.getMyBookings(1L);

        assertEquals(1, response.size());
        assertEquals(1L, response.get(0).getBookingId());
        assertEquals("Live Music Concert", response.get(0).getEventName());
        assertEquals(2, response.get(0).getTicketCount());
        assertEquals(BookingStatus.CONFIRMED, response.get(0).getStatus());
    }

    // 15. Empty booking list

    @Test
    void shouldReturnEmptyListWhenUserHasNoBookings() {

        when(bookingRepo.findByUserId(1L))
                .thenReturn(List.of());

        List<BookingResponse> response =
                bookingService.getMyBookings(1L);

        assertEquals(0, response.size());
    }

    // 16. Negative ticket count

    @Test
    void shouldRejectBookingWhenTicketCountIsNegative() {

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setAvailableSeats(100);
        event.setDateTime(LocalDateTime.now().plusDays(5));

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        BookingRequest request = new BookingRequest();
        request.setEventId(1L);
        request.setTicketCount(-1);

        assertThrows(RuntimeException.class,
                () -> bookingService.bookTickets(1L, request));

        assertEquals(100, event.getAvailableSeats());
        verify(bookingRepo, never()).save(any());
    }

    // 17. Null ticket count

    @Test
    void shouldRejectBookingWhenTicketCountIsNull() {

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setAvailableSeats(100);
        event.setDateTime(LocalDateTime.now().plusDays(5));

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        BookingRequest request = new BookingRequest();
        request.setEventId(1L);
        request.setTicketCount(null);

        assertThrows(RuntimeException.class,
                () -> bookingService.bookTickets(1L, request));

        assertEquals(100, event.getAvailableSeats());
        verify(bookingRepo, never()).save(any());
    }

    // 18. Seats must remain unchanged after insufficient booking

    @Test
    void shouldNotChangeSeatsWhenBookingHasInsufficientSeats() {

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setAvailableSeats(2);
        event.setDateTime(LocalDateTime.now().plusDays(5));

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        BookingRequest request = new BookingRequest();
        request.setEventId(1L);
        request.setTicketCount(5);

        assertThrows(RuntimeException.class,
                () -> bookingService.bookTickets(1L, request));

        assertEquals(2, event.getAvailableSeats());
        verify(bookingRepo, never()).save(any());
    }
}
