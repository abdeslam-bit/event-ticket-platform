package com.example.ticket_platform.exceptions;

public class TicketsSoldOutException extends EventTicketException {

  public TicketsSoldOutException() {
  }

  public TicketsSoldOutException(String message) {
    super(message);
  }

  public TicketsSoldOutException(String message, Throwable cause) {
    super(message, cause);
  }

  public TicketsSoldOutException(
      String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
    super(message, cause, enableSuppression, writableStackTrace);
  }

  public TicketsSoldOutException(Throwable cause) {
    super(cause);
  }
}
