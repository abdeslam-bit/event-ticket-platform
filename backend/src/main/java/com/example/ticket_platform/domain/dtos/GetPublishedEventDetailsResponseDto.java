package com.example.ticket_platform.domain.dtos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record GetPublishedEventDetailsResponseDto(
    UUID id,
    String name,
    LocalDateTime start,
    LocalDateTime end,
    String venue,
    List<GetPublishedEventDetailsTicketTypesResponseDto> ticketTypes
) {
  public GetPublishedEventDetailsResponseDto {
    ticketTypes = ticketTypes == null ? List.of() : ticketTypes;
  }
}
