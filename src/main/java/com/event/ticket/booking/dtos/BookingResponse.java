package com.event.ticket.booking.dtos;

import com.event.ticket.booking.enums.BookingStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class BookingResponse {

    private Long bookingId;
    private Long eventId;
    private String eventName;
    private Integer ticketCount;
    private BigDecimal totalPrice;
    private LocalDateTime bookingTime;
    private BookingStatus status;
}