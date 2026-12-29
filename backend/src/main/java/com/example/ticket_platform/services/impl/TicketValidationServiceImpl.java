package com.example.ticket_platform.services.impl;

import com.example.ticket_platform.domain.entities.QrCode;
import com.example.ticket_platform.domain.entities.QrCodeStatusEnum;
import com.example.ticket_platform.domain.entities.Ticket;
import com.example.ticket_platform.domain.entities.TicketValidation;
import com.example.ticket_platform.domain.entities.TicketValidationMethod;
import com.example.ticket_platform.domain.entities.TicketValidationStatusEnum;
import com.example.ticket_platform.exceptions.QrCodeNotFoundException;
import com.example.ticket_platform.exceptions.TicketNotFoundException;
import com.example.ticket_platform.repository.QrCodeRepository;
import com.example.ticket_platform.repository.TicketRepository;
import com.example.ticket_platform.repository.TicketValidationRepository;
import com.example.ticket_platform.services.TicketValidationService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketValidationServiceImpl implements TicketValidationService {

  private final QrCodeRepository qrCodeRepository;
  private final TicketValidationRepository ticketValidationRepository;
  private final TicketRepository ticketRepository;

  @Override
  @Transactional
  public TicketValidation validateTicketByQrCode(UUID qrCodeId) {
    QrCode qrCode = qrCodeRepository.findByIdAndStatus(qrCodeId, QrCodeStatusEnum.ACTIVE)
        .orElseThrow(() -> new QrCodeNotFoundException(
            String.format("QR Code with ID %s was not found", qrCodeId)));

    Ticket ticket = qrCode.getTicket();
    return validateTicket(ticket, TicketValidationMethod.QR_SCAN);
  }

  @Override
  @Transactional
  public TicketValidation validateTicketManually(UUID ticketId) {
    Ticket ticket = ticketRepository.findById(ticketId)
        .orElseThrow(() -> new TicketNotFoundException(
            String.format("Ticket with ID %s was not found", ticketId)));

    return validateTicket(ticket, TicketValidationMethod.MANUAL);
  }

  private TicketValidation validateTicket(Ticket ticket, TicketValidationMethod method) {
    boolean alreadyValidated = ticket.getValidations().stream()
        .anyMatch(v -> TicketValidationStatusEnum.VALID.equals(v.getStatus()));

    TicketValidationStatusEnum status = alreadyValidated
        ? TicketValidationStatusEnum.INVALID
        : TicketValidationStatusEnum.VALID;

    TicketValidation ticketValidation = TicketValidation.builder()
        .ticket(ticket)
        .validationMethod(method)
        .status(status)
        .build();

    return ticketValidationRepository.save(ticketValidation);
  }
}
