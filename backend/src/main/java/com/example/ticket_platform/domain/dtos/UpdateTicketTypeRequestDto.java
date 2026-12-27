package com.example.ticket_platform.domain.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.UUID;

public record UpdateTicketTypeRequestDto(
    UUID id,

    @NotBlank(message = "Ticket type name is required")
    String name,

    @NotNull(message = "Price is required")
    @PositiveOrZero(message = "Price must be zero or greater")
    BigDecimal price,

    String description,

    @PositiveOrZero(message = "Total available must be zero or greater")
    Integer totalAvailable
) {

}
