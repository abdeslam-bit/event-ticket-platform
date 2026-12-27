package com.example.ticket_platform.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateTicketTypeRequest(
    UUID id,
    String name,
    BigDecimal price,
    String description,
    Integer totalAvailable
) {

}
