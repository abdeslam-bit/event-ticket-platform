package com.example.ticket_platform.domain.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record GetEventDetailsTicketTypesResponseDto(
    UUID id,
    String name,
    BigDecimal price,
    String description,
    Integer totalAvailable,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {

}
