package com.example.ticket_platform.services.impl;

import com.example.ticket_platform.domain.entities.QrCode;
import com.example.ticket_platform.domain.entities.Ticket;
import com.example.ticket_platform.domain.entities.TicketStatusEnum;
import com.example.ticket_platform.domain.entities.TicketType;
import com.example.ticket_platform.domain.entities.User;
import com.example.ticket_platform.exceptions.TicketTypeNotFoundException;
import com.example.ticket_platform.exceptions.TicketsSoldOutException;
import com.example.ticket_platform.exceptions.UserNotFoundException;
import com.example.ticket_platform.repository.TicketRepository;
import com.example.ticket_platform.repository.TicketTypeRepository;
import com.example.ticket_platform.repository.UserRepository;
import com.example.ticket_platform.services.QrCodeService;
import com.example.ticket_platform.services.TicketTypeService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketTypeServiceImpl implements TicketTypeService {

  private final UserRepository userRepository;
  private final TicketTypeRepository ticketTypeRepository;
  private final TicketRepository ticketRepository;
  private final QrCodeService qrCodeService;

  @Override
  @Transactional
  public Ticket purchaseTicket(UUID userId, UUID ticketTypeId) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new UserNotFoundException(
            String.format("User with ID %s was not found", userId)));

    TicketType ticketType = ticketTypeRepository.findByIdWithLock(ticketTypeId)
        .orElseThrow(() -> new TicketTypeNotFoundException(
            String.format("Ticket type with ID %s was not found", ticketTypeId)));

    int purchasedTickets = ticketRepository.countByTicketTypeId(ticketType.getId());
    Integer totalAvailable = ticketType.getTotalAvailable();

    if (totalAvailable != null && purchasedTickets >= totalAvailable) {
      throw new TicketsSoldOutException();
    }

    Ticket ticket = Ticket.builder()
        .status(TicketStatusEnum.PURCHASED)
        .ticketType(ticketType)
        .purchaser(user)
        .build();

    Ticket savedTicket = ticketRepository.save(ticket);
    QrCode qrCode = qrCodeService.generateQrCode(savedTicket);
    savedTicket.getQrCodes().add(qrCode);

    return ticketRepository.save(savedTicket);
  }
}
