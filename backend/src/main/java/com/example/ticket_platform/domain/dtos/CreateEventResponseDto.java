package com.example.ticket_platform.domain.dtos;

import com.example.ticket_platform.domain.entities.EventStatusEnum;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CreateEventResponseDto(
    UUID id,
    String name,
    LocalDateTime start,
    LocalDateTime end,
    String venue,
    LocalDateTime salesStart,
    LocalDateTime salesEnd,
    EventStatusEnum status,
    List<CreateTicketTypeResponseDto> ticketTypes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {

}
