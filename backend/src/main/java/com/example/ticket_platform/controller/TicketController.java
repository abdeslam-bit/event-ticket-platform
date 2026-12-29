package com.example.ticket_platform.controller;

import com.example.ticket_platform.domain.dtos.GetTicketResponseDto;
import com.example.ticket_platform.domain.dtos.ListTicketResponseDto;
import com.example.ticket_platform.mappers.TicketMapper;
import com.example.ticket_platform.services.QrCodeService;
import com.example.ticket_platform.services.TicketService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {

  private final TicketService ticketService;
  private final TicketMapper ticketMapper;
  private final QrCodeService qrCodeService;

  @GetMapping
  public ResponseEntity<Page<ListTicketResponseDto>> listTickets(
      @AuthenticationPrincipal Jwt jwt,
      Pageable pageable) {

    UUID userId = parseUserId(jwt);
    Page<ListTicketResponseDto> tickets = ticketService.listTicketsForUser(userId, pageable)
        .map(ticketMapper::toListTicketResponseDto);

    return ResponseEntity.ok(tickets);
  }

  @GetMapping(path = "/{ticketId}")
  public ResponseEntity<GetTicketResponseDto> getTicket(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID ticketId) {

    UUID userId = parseUserId(jwt);
    return ticketService.getTicketForUser(userId, ticketId)
        .map(ticketMapper::toGetTicketResponseDto)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @GetMapping(path = "/{ticketId}/qr-codes")
  public ResponseEntity<byte[]> getTicketQrCode(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID ticketId) {

    UUID userId = parseUserId(jwt);
    byte[] qrCodeImage = qrCodeService.getQrCodeImageForUserAndTicket(userId, ticketId);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.IMAGE_PNG);
    headers.setContentLength(qrCodeImage.length);

    return ResponseEntity.ok()
        .headers(headers)
        .body(qrCodeImage);
  }

  private UUID parseUserId(Jwt jwt) {
    return UUID.fromString(jwt.getSubject());
  }
}
