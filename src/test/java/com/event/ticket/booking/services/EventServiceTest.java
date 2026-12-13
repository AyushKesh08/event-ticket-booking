
package com.event.ticket.booking.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.event.ticket.booking.dtos.EventRequest;
import com.event.ticket.booking.entities.EventEntity;
import com.event.ticket.booking.enums.EventCategory;
import com.event.ticket.booking.repos.BookingRepo;
import com.event.ticket.booking.repos.EventRepo;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepo eventRepo;
    
    @Mock
    private BookingRepo bookingRepo;

    @InjectMocks
    private EventService eventService;

    private EventRequest createRequest() {
        EventRequest request = new EventRequest();
        request.setEventCode("EVT101");
        request.setName("Tech Conference");
        request.setVenue("Jabalpur Auditorium");
        request.setCategory(EventCategory.CONFERENCE);
        request.setDateTime(LocalDateTime.now().plusDays(10));
        request.setTicketPrice(new BigDecimal("500"));
        request.setAvailableSeats(100);
        return request;
    }

    private EventEntity createEvent() {
        EventEntity event = new EventEntity();
        event.setEventCode("EVT101");
        event.setName("Tech Conference");
        event.setVenue("Jabalpur Auditorium");
        event.setCategory(EventCategory.CONFERENCE);
        event.setDateTime(LocalDateTime.now().plusDays(10));
        event.setTicketPrice(new BigDecimal("500"));
        event.setAvailableSeats(100);
        return event;
    }

    // 1. Create event successfully
    @Test
    void shouldCreateEventSuccessfully() {
        EventRequest request = createRequest();
        EventEntity savedEvent = createEvent();

        when(eventRepo.existsByEventCode("EVT101")).thenReturn(false);
        when(eventRepo.save(any(EventEntity.class))).thenReturn(savedEvent);

        EventEntity result = eventService.createEvent(request);

        assertNotNull(result);
        assertEquals("EVT101", result.getEventCode());
        assertEquals("Tech Conference", result.getName());
        assertEquals(100, result.getAvailableSeats());

        verify(eventRepo).save(any(EventEntity.class));
    }

    // 2. Reject duplicate event code
    @Test
    void shouldRejectDuplicateEventCode() {
        EventRequest request = createRequest();

        when(eventRepo.existsByEventCode("EVT101")).thenReturn(true);

        assertThrows(RuntimeException.class,
                () -> eventService.createEvent(request));

        verify(eventRepo, never()).save(any(EventEntity.class));
    }

    // 3. Update event successfully
    @Test
    void shouldUpdateEventSuccessfully() {
        EventEntity event = createEvent();
        EventRequest request = createRequest();
        request.setEventCode("EVT102");
        request.setName("Updated Conference");

        when(eventRepo.findById(1L)).thenReturn(Optional.of(event));
        when(eventRepo.existsByEventCode("EVT102")).thenReturn(false);
        when(eventRepo.save(any(EventEntity.class))).thenReturn(event);

        EventEntity result = eventService.updateEvent(1L, request);

        assertEquals("EVT102", result.getEventCode());
        assertEquals("Updated Conference", result.getName());

        verify(eventRepo).save(event);
    }

    // 4. Reject update with duplicate event code
    @Test
    void shouldRejectUpdateWithDuplicateEventCode() {
        EventEntity event = createEvent();
        EventRequest request = createRequest();
        request.setEventCode("EVT102");

        when(eventRepo.findById(1L)).thenReturn(Optional.of(event));
        when(eventRepo.existsByEventCode("EVT102")).thenReturn(true);

        assertThrows(RuntimeException.class,
                () -> eventService.updateEvent(1L, request));

        verify(eventRepo, never()).save(any(EventEntity.class));
    }

    // 5. Reject update when event does not exist
    @Test
    void shouldRejectUpdateWhenEventDoesNotExist() {
        when(eventRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> eventService.updateEvent(1L, createRequest()));

        verify(eventRepo, never()).save(any(EventEntity.class));
    }

    // 6. Delete event successfully
    @Test
    void shouldDeleteEventSuccessfully() {
        EventEntity event = createEvent();

        when(eventRepo.findById(1L)).thenReturn(Optional.of(event));

        when(bookingRepo.existsByEventId(1L)).thenReturn(false);
        
        assertDoesNotThrow(() -> eventService.deleteEvent(1L));

        verify(eventRepo).delete(event);
    }

    // 7. Reject deletion when event does not exist
    @Test
    void shouldRejectDeleteWhenEventDoesNotExist() {
        when(eventRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> eventService.deleteEvent(1L));

        verify(eventRepo, never()).delete(any(EventEntity.class));
    }

    // 8. Get upcoming events
    @Test
    void shouldReturnUpcomingEvents() {
        List<EventEntity> events = List.of(createEvent());

        when(eventRepo.findByDateTimeAfter(any(LocalDateTime.class)))
                .thenReturn(events);

        List<EventEntity> result = eventService.getUpcomingEvents();

        assertEquals(1, result.size());
        assertEquals("EVT101", result.get(0).getEventCode());

        verify(eventRepo).findByDateTimeAfter(any(LocalDateTime.class));
    }

    // 9. Get event by ID successfully
    @Test
    void shouldReturnEventById() {
        EventEntity event = createEvent();

        when(eventRepo.findById(1L)).thenReturn(Optional.of(event));

        EventEntity result = eventService.getEventById(1L);

        assertNotNull(result);
        assertEquals("EVT101", result.getEventCode());
    }

    // 10. Reject when event ID does not exist
    @Test
    void shouldRejectWhenEventIdDoesNotExist() {
        when(eventRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> eventService.getEventById(1L));
    }

    // 11. Search events successfully
    @Test
    void shouldSearchEventsSuccessfully() {
        List<EventEntity> events = List.of(createEvent());

        when(eventRepo.searchEvents(
                eq("Tech"),
                eq("Jabalpur"),
                eq(EventCategory.CONFERENCE),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                eq(new BigDecimal("100")),
                eq(new BigDecimal("1000"))
        )).thenReturn(events);

        List<EventEntity> result = eventService.searchEvents(
                "Tech",
                "Jabalpur",
                EventCategory.CONFERENCE,
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(30),
                new BigDecimal("100"),
                new BigDecimal("1000")
        );

        assertEquals(1, result.size());
        assertEquals("Tech Conference", result.get(0).getName());
    }

    // 12. Reject invalid date range
    @Test
    void shouldRejectInvalidDateRange() {
        LocalDateTime startDate = LocalDateTime.now().plusDays(20);
        LocalDateTime endDate = LocalDateTime.now().plusDays(10);

        assertThrows(RuntimeException.class,
                () -> eventService.searchEvents(
                        null, null, null,
                        startDate, endDate, null, null));

        verify(eventRepo, never()).searchEvents(
                any(), any(), any(), any(), any(), any(), any());
    }

    // 13. Reject invalid price range
    @Test
    void shouldRejectInvalidPriceRange() {
        BigDecimal minPrice = new BigDecimal("1000");
        BigDecimal maxPrice = new BigDecimal("500");

        assertThrows(RuntimeException.class,
                () -> eventService.searchEvents(
                        null, null, null,
                        null, null, minPrice, maxPrice));

        verify(eventRepo, never()).searchEvents(
                any(), any(), any(), any(), any(), any(), any());
    }

    // 14. Add seats successfully
    @Test
    void shouldAddSeatsSuccessfully() {
        EventEntity event = createEvent();

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));
        when(eventRepo.save(event)).thenReturn(event);

        EventEntity result = eventService.addSeats(1L, 50);

        assertEquals(150, result.getAvailableSeats());

        verify(eventRepo).save(event);
    }

    // 15. Reject invalid seat count
    @Test
    void shouldRejectInvalidSeatCount() {
        assertThrows(RuntimeException.class,
                () -> eventService.addSeats(1L, 0));

        verify(eventRepo, never()).findByIdForUpdate(anyLong());
    }

    // 16. Reject adding seats when event does not exist
    @Test
    void shouldRejectAddSeatsWhenEventDoesNotExist() {
        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> eventService.addSeats(1L, 50));

        verify(eventRepo, never()).save(any(EventEntity.class));
    }
    
    @Test
    void shouldRejectDeleteWhenEventHasBookings() {

        Long eventId = 1L;

        EventEntity event = new EventEntity();
        event.setId(eventId);

        when(eventRepo.findById(eventId))
                .thenReturn(Optional.of(event));

        when(bookingRepo.existsByEventId(eventId))
                .thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> eventService.deleteEvent(eventId)
        );

        assertEquals(
                "Cannot delete event because bookings exist",
                exception.getMessage()
        );

        verify(eventRepo, never()).delete(any(EventEntity.class));
    }
    
    @Test
    void shouldRejectAddingSeatsWhenIntegerLimitIsExceeded() {

        EventEntity event = new EventEntity();
        event.setId(1L);
        event.setAvailableSeats(Integer.MAX_VALUE - 5);

        when(eventRepo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> eventService.addSeats(1L, 10)
        );

        assertEquals(
                "Total available seats exceed the maximum limit",
                exception.getMessage()
        );

        verify(eventRepo, never()).save(any(EventEntity.class));
    }
    
}
