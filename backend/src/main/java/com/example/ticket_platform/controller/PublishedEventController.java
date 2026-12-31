package com.example.ticket_platform.controller;

import com.example.ticket_platform.domain.dtos.GetPublishedEventDetailsResponseDto;
import com.example.ticket_platform.domain.dtos.ListPublishedEventResponseDto;
import com.example.ticket_platform.domain.entities.Event;
import com.example.ticket_platform.mappers.EventMapper;
import com.example.ticket_platform.services.EventService;
import com.example.ticket_platform.services.PublishedEventCacheService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/published-events")
@RequiredArgsConstructor
public class PublishedEventController {

  private final EventService eventService;
  private final EventMapper eventMapper;
  private final PublishedEventCacheService publishedEventCacheService;

  @GetMapping
  public ResponseEntity<Page<ListPublishedEventResponseDto>> listPublishedEvents(
      @RequestParam(required = false) String q,
      Pageable pageable) { 

    Page<Event> events = (q != null && !q.isBlank())
        ? eventService.searchPublishedEvents(q, pageable)
        : eventService.listPublishedEvents(pageable);

    return ResponseEntity.ok(events.map(eventMapper::toListPublishedEventResponseDto));
  }

  @GetMapping(path = "/{eventId}")
  public ResponseEntity<GetPublishedEventDetailsResponseDto> getPublishedEvent(
      @PathVariable UUID eventId) {

    GetPublishedEventDetailsResponseDto responseDto =
        publishedEventCacheService.getPublishedEventDetails(eventId);

    if (responseDto == null) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(responseDto);
  }
}
