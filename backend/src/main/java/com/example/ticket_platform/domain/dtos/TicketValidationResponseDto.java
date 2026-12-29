package com.example.ticket_platform.domain.dtos;

import com.example.ticket_platform.domain.entities.TicketValidationStatusEnum;
import java.util.UUID;

public record TicketValidationResponseDto(
    UUID ticketId,
    TicketValidationStatusEnum status
) {

}
