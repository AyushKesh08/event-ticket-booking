package com.event.ticket.booking.controllers;

import com.event.ticket.booking.dtos.EventRequest;
import com.event.ticket.booking.entities.EventEntity;
import com.event.ticket.booking.services.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.event.ticket.booking.security.JwtAuthenticationFilter;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(EventController.class)
class EventControllerTest {
    @MockitoBean JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired MockMvc mvc;
    @MockitoBean EventService eventService;
    @Test void listUpcomingEventsReturnsOk() throws Exception {
        when(eventService.getUpcomingEvents()).thenReturn(List.of());
        mvc.perform(get("/api/events")).andExpect(status().isOk()).andExpect(content().json("[]"));
    }
    @Test void getEventByIdReturnsOk() throws Exception {
        EventEntity e = new EventEntity(); e.setId(7L); e.setName("Concert"); when(eventService.getEventById(7L)).thenReturn(e);
        mvc.perform(get("/api/events/7")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }
    @Test void createEventReturnsCreated() throws Exception {
        when(eventService.createEvent(any(EventRequest.class))).thenReturn(new EventEntity());
        mvc.perform(post("/api/events").contentType(MediaType.APPLICATION_JSON).content("""
            {"eventCode":"EVT1","name":"Concert","venue":"Jabalpur","category":"CONCERT","dateTime":"2099-12-25T18:00:00","ticketPrice":500,"availableSeats":50}
            """ )).andExpect(status().isCreated());
    }
    @Test void invalidCreateEventReturnsBadRequest() throws Exception {
        mvc.perform(post("/api/events").contentType(MediaType.APPLICATION_JSON).content("{}" )).andExpect(status().isBadRequest());
    }
    @Test void updateEventReturnsOk() throws Exception {
        when(eventService.updateEvent(eq(7L), any(EventRequest.class))).thenReturn(new EventEntity());
        mvc.perform(put("/api/events/7").contentType(MediaType.APPLICATION_JSON).content("""
            {"eventCode":"EVT1","name":"Concert","venue":"Jabalpur","category":"CONCERT","dateTime":"2099-12-25T18:00:00","ticketPrice":500,"availableSeats":50}
            """ )).andExpect(status().isOk());
    }
    @Test void deleteEventReturnsNoContent() throws Exception {
        mvc.perform(delete("/api/events/7")).andExpect(status().isNoContent()); verify(eventService).deleteEvent(7L);
    }
    @Test void addSeatsReturnsOk() throws Exception {
        when(eventService.addSeats(7L, 5)).thenReturn(new EventEntity());
        mvc.perform(post("/api/events/7/add-seats").contentType(MediaType.APPLICATION_JSON).content("{\"seats\":5}"))
            .andExpect(status().isOk());
    }
}
