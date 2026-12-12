
package com.event.ticket.booking.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddSeatsRequest {

    @NotNull(message = "Seats are required")
    @Min(value = 1, message = "At least 1 seat must be added")
    private Integer seats;
}
