package com.example.ticket_platform.domain;

import com.example.ticket_platform.domain.entities.EventStatusEnum;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UpdateEventRequest(
    UUID id,
    String name,
    LocalDateTime start,
    LocalDateTime end,
    String venue,
    LocalDateTime salesStart,
    LocalDateTime salesEnd,
    EventStatusEnum status,
    List<UpdateTicketTypeRequest> ticketTypes
) {

}
