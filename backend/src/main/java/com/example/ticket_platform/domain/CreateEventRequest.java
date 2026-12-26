package com.example.ticket_platform.domain;

import com.example.ticket_platform.domain.entities.EventStatusEnum;
import java.time.LocalDateTime;
import java.util.List;

public record CreateEventRequest(
    String name,
    LocalDateTime start,
    LocalDateTime end,
    String venue,
    LocalDateTime salesStart,
    LocalDateTime salesEnd,
    EventStatusEnum status,
    List<CreateTicketTypeRequest> ticketTypes
) {

}
