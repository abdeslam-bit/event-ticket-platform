package com.example.ticket_platform.controller;

import com.example.ticket_platform.domain.CreateEventRequest;
import com.example.ticket_platform.domain.UpdateEventRequest;
import com.example.ticket_platform.domain.dtos.CreateEventRequestDto;
import com.example.ticket_platform.domain.dtos.CreateEventResponseDto;
import com.example.ticket_platform.domain.dtos.GetEventDetailsResponseDto;
import com.example.ticket_platform.domain.dtos.ListEventResponseDto;
import com.example.ticket_platform.domain.dtos.UpdateEventRequestDto;
import com.example.ticket_platform.domain.dtos.UpdateEventResponseDto;
import com.example.ticket_platform.domain.entities.Event;
import com.example.ticket_platform.mappers.EventMapper;
import com.example.ticket_platform.services.EventService;
import com.example.ticket_platform.services.PublishedEventCacheService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

  private final EventMapper eventMapper;
  private final EventService eventService;
  private final PublishedEventCacheService publishedEventCacheService;

  @PostMapping
  public ResponseEntity<CreateEventResponseDto> createEvent(
      @AuthenticationPrincipal Jwt jwt,
      @Valid @RequestBody CreateEventRequestDto createEventRequestDto) {

    UUID userId = parseUserId(jwt);
    CreateEventRequest createEventRequest = eventMapper.fromDto(createEventRequestDto);
    Event createdEvent = eventService.createEvent(userId, createEventRequest);
    CreateEventResponseDto responseDto = eventMapper.toDto(createdEvent);

    return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
  }

  @GetMapping
  public ResponseEntity<Page<ListEventResponseDto>> listEvents(
      @AuthenticationPrincipal Jwt jwt,
      Pageable pageable) {

    UUID userId = parseUserId(jwt);
    Page<Event> events = eventService.listEventsForOrganizer(userId, pageable);
    return ResponseEntity.ok(events.map(eventMapper::toListEventResponseDto));
  }

  @GetMapping(path = "/{eventId}")
  public ResponseEntity<GetEventDetailsResponseDto> getEvent(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID eventId) {

    UUID userId = parseUserId(jwt);
    return eventService.getEventForOrganizer(userId, eventId)
        .map(eventMapper::toGetEventDetailsResponseDto)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PutMapping(path = "/{eventId}")
  public ResponseEntity<UpdateEventResponseDto> updateEvent(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID eventId,
      @Valid @RequestBody UpdateEventRequestDto updateEventRequestDto) {

    UUID userId = parseUserId(jwt);
    UpdateEventRequest updateEventRequest = eventMapper.fromDto(updateEventRequestDto);
    Event updatedEvent = eventService.updateEventForOrganizer(userId, eventId, updateEventRequest);
    publishedEventCacheService.evictPublishedEventDetails(eventId);
    UpdateEventResponseDto responseDto = eventMapper.toUpdateEventResponseDto(updatedEvent);

    return ResponseEntity.ok(responseDto);
  }

  @DeleteMapping(path = "/{eventId}")
  public ResponseEntity<Void> deleteEvent(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID eventId) {

    UUID userId = parseUserId(jwt);
    eventService.deleteEventForOrganizer(userId, eventId);
    publishedEventCacheService.evictPublishedEventDetails(eventId);
    return ResponseEntity.noContent().build();
  }

  private UUID parseUserId(Jwt jwt) {
    return UUID.fromString(jwt.getSubject());
  }
}
