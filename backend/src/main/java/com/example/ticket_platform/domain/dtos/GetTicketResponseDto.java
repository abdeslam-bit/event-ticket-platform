package com.example.ticket_platform.domain.dtos;

import com.example.ticket_platform.domain.entities.TicketStatusEnum;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record GetTicketResponseDto(
    UUID id,
    TicketStatusEnum status,
    BigDecimal price,
    String description,
    String eventName,
    String eventVenue,
    LocalDateTime eventStart,
    LocalDateTime eventEnd
) {

}
