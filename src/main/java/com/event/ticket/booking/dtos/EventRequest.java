package com.event.ticket.booking.dtos;

import com.event.ticket.booking.enums.EventCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class EventRequest {

    @NotBlank(message = "Event code is required")
    private String eventCode;

    @NotBlank(message = "Event name is required")
    private String name;

    @NotBlank(message = "Venue is required")
    private String venue;

    @NotNull(message = "Category is required")
    private EventCategory category;

    @NotNull(message = "Event date and time are required")
    @Future(message = "Event date must be in the future")
    private LocalDateTime dateTime;

    @NotNull(message = "Ticket price is required")
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal ticketPrice;

    @NotNull(message = "Available seats are required")
    @Min(value = 1, message = "At least one seat is required")
    private Integer availableSeats;
}