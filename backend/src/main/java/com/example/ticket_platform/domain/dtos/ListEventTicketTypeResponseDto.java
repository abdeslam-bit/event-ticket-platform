package com.example.ticket_platform.domain.dtos;

import java.math.BigDecimal;
import java.util.UUID;

public record ListEventTicketTypeResponseDto(
    UUID id,
    String name,
    BigDecimal price,
    String description,
    Integer totalAvailable
) {

}
