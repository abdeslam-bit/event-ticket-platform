package com.example.ticket_platform.controller;

import com.example.ticket_platform.domain.dtos.ErrorDto;
import com.example.ticket_platform.exceptions.EventNotFoundException;
import com.example.ticket_platform.exceptions.EventUpdateException;
import com.example.ticket_platform.exceptions.QrCodeGenerationException;
import com.example.ticket_platform.exceptions.QrCodeNotFoundException;
import com.example.ticket_platform.exceptions.TicketNotFoundException;
import com.example.ticket_platform.exceptions.TicketTypeNotFoundException;
import com.example.ticket_platform.exceptions.TicketsSoldOutException;
import com.example.ticket_platform.exceptions.UserNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler(UserNotFoundException.class)
  public ResponseEntity<ErrorDto> handleUserNotFoundException(UserNotFoundException ex) {
    log.error("Caught UserNotFoundException", ex);
    String errorMessage = ex.getMessage() != null ? ex.getMessage() : "User not found";
    return new ResponseEntity<>(new ErrorDto(errorMessage), HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(EventNotFoundException.class)
  public ResponseEntity<ErrorDto> handleEventNotFoundException(EventNotFoundException ex) {
    log.error("Caught EventNotFoundException", ex);
    String errorMessage = ex.getMessage() != null ? ex.getMessage() : "Event not found";
    return new ResponseEntity<>(new ErrorDto(errorMessage), HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(TicketTypeNotFoundException.class)
  public ResponseEntity<ErrorDto> handleTicketTypeNotFoundException(TicketTypeNotFoundException ex) {
    log.error("Caught TicketTypeNotFoundException", ex);
    String errorMessage = ex.getMessage() != null ? ex.getMessage() : "Ticket type not found";
    return new ResponseEntity<>(new ErrorDto(errorMessage), HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(EventUpdateException.class)
  public ResponseEntity<ErrorDto> handleEventUpdateException(EventUpdateException ex) {
    log.error("Caught EventUpdateException", ex);
    String errorMessage = ex.getMessage() != null ? ex.getMessage() : "Unable to update event";
    return new ResponseEntity<>(new ErrorDto(errorMessage), HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(TicketNotFoundException.class)
  public ResponseEntity<ErrorDto> handleTicketNotFoundException(TicketNotFoundException ex) {
    log.error("Caught TicketNotFoundException", ex);
    String errorMessage = ex.getMessage() != null ? ex.getMessage() : "Ticket not found";
    return new ResponseEntity<>(new ErrorDto(errorMessage), HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(TicketsSoldOutException.class)
  public ResponseEntity<ErrorDto> handleTicketsSoldOutException(TicketsSoldOutException ex) {
    log.error("Caught TicketsSoldOutException", ex);
    String errorMessage = ex.getMessage() != null ? ex.getMessage() : "Tickets are sold out for this ticket type";
    return new ResponseEntity<>(new ErrorDto(errorMessage), HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(QrCodeNotFoundException.class)
  public ResponseEntity<ErrorDto> handleQrCodeNotFoundException(QrCodeNotFoundException ex) {
    log.error("Caught QrCodeNotFoundException", ex);
    String errorMessage = ex.getMessage() != null ? ex.getMessage() : "QR code not found";
    return new ResponseEntity<>(new ErrorDto(errorMessage), HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(QrCodeGenerationException.class)
  public ResponseEntity<ErrorDto> handleQrCodeGenerationException(QrCodeGenerationException ex) {
    log.error("Caught QrCodeGenerationException", ex);
    String errorMessage = ex.getMessage() != null ? ex.getMessage() : "Unable to generate QR code";
    return new ResponseEntity<>(new ErrorDto(errorMessage), HttpStatus.INTERNAL_SERVER_ERROR);
  }
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorDto> handleMethodArgumentNotValidException(
      MethodArgumentNotValidException ex) {
    log.error("Caught MethodArgumentNotValidException", ex);
    String errorMessage = ex.getBindingResult().getFieldErrors().stream()
        .findFirst()
        .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
        .orElse("Validation error occurred");
    return new ResponseEntity<>(new ErrorDto(errorMessage), HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorDto> handleConstraintViolationException(
      ConstraintViolationException ex) {
    log.error("Caught ConstraintViolationException", ex);
    String errorMessage = ex.getConstraintViolations().stream()
        .findFirst()
        .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
        .orElse("Constraint violation occurred");
    return new ResponseEntity<>(new ErrorDto(errorMessage), HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorDto> handleException(Exception ex) {
    log.error("Caught exception", ex);
    return new ResponseEntity<>(
        new ErrorDto("An unknown error occurred"),
        HttpStatus.INTERNAL_SERVER_ERROR);
  }
}
