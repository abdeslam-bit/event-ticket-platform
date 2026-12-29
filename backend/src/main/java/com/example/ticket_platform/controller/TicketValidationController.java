package com.example.ticket_platform.controller;

import com.example.ticket_platform.domain.dtos.TicketValidationRequestDto;
import com.example.ticket_platform.domain.dtos.TicketValidationResponseDto;
import com.example.ticket_platform.domain.entities.TicketValidation;
import com.example.ticket_platform.domain.entities.TicketValidationMethod;
import com.example.ticket_platform.mappers.TicketValidationMapper;
import com.example.ticket_platform.services.TicketValidationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ticket-validations")
@RequiredArgsConstructor
public class TicketValidationController {

  private final TicketValidationService ticketValidationService;
  private final TicketValidationMapper ticketValidationMapper;

  @PostMapping
  public ResponseEntity<TicketValidationResponseDto> validateTicket(
      @Valid @RequestBody TicketValidationRequestDto requestDto) {

    TicketValidation ticketValidation = TicketValidationMethod.MANUAL.equals(requestDto.method())
        ? ticketValidationService.validateTicketManually(requestDto.id())
        : ticketValidationService.validateTicketByQrCode(requestDto.id());

    return ResponseEntity.ok(ticketValidationMapper.toTicketValidationResponseDto(ticketValidation));
  }
}
