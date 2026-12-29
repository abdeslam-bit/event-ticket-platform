package com.example.ticket_platform.services;

import com.example.ticket_platform.domain.entities.QrCode;
import com.example.ticket_platform.domain.entities.Ticket;
import java.util.UUID;

public interface QrCodeService {

  QrCode generateQrCode(Ticket ticket);

  byte[] getQrCodeImageForUserAndTicket(UUID userId, UUID ticketId);
}
