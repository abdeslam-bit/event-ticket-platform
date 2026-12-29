package com.example.ticket_platform.domain.dtos;

import com.example.ticket_platform.domain.entities.TicketStatusEnum;
import java.util.UUID;

public record ListTicketResponseDto(
    UUID id,
    TicketStatusEnum status,
    ListTicketTicketTypeResponseDto ticketType
) {

}
