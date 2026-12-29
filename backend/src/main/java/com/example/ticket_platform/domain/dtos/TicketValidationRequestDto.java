package com.example.ticket_platform.domain.dtos;

import com.example.ticket_platform.domain.entities.TicketValidationMethod;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record TicketValidationRequestDto(
    @NotNull(message = "Ticket or QR code ID is required")
    UUID id,

    @NotNull(message = "Validation method is required")
    TicketValidationMethod method
) {

}
