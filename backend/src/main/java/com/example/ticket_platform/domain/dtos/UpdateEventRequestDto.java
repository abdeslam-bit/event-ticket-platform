package com.example.ticket_platform.domain.dtos;

import com.example.ticket_platform.domain.entities.EventStatusEnum;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UpdateEventRequestDto(
    @NotNull(message = "Event ID must be provided")
    UUID id,

    @NotBlank(message = "Event name is required")
    String name,

    @NotNull(message = "Start time is required")
    LocalDateTime start,

    @NotNull(message = "End time is required")
    LocalDateTime end,

    @NotBlank(message = "Venue is required")
    String venue,

    @NotNull(message = "Sales start time is required")
    LocalDateTime salesStart,

    @NotNull(message = "Sales end time is required")
    LocalDateTime salesEnd,

    @NotNull(message = "Event status is required")
    EventStatusEnum status,

    @NotEmpty(message = "At least one ticket type is required")
    @Valid
    List<UpdateTicketTypeRequestDto> ticketTypes
) {

}
