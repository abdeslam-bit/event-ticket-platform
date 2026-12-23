package com.example.ticket_platform.domain.dtos;

import java.math.BigDecimal;

public record CreateTicketTypeRequest(
    String name,
    BigDecimal price,
    String description,
    Integer totalAvailable
) {

}
