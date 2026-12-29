package com.example.ticket_platform.services;

import com.example.ticket_platform.domain.entities.TicketValidation;
import java.util.UUID;

public interface TicketValidationService {

  TicketValidation validateTicketByQrCode(UUID qrCodeId);

  TicketValidation validateTicketManually(UUID ticketId);
}
