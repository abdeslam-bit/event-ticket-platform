package com.example.ticket_platform.services.impl;

import com.example.ticket_platform.domain.CreateEventRequest;
import com.example.ticket_platform.domain.UpdateEventRequest;
import com.example.ticket_platform.domain.UpdateTicketTypeRequest;
import com.example.ticket_platform.domain.entities.Event;
import com.example.ticket_platform.domain.entities.EventStatusEnum;
import com.example.ticket_platform.domain.entities.TicketType;
import com.example.ticket_platform.domain.entities.User;
import com.example.ticket_platform.exceptions.EventNotFoundException;
import com.example.ticket_platform.exceptions.EventUpdateException;
import com.example.ticket_platform.exceptions.TicketTypeNotFoundException;
import com.example.ticket_platform.exceptions.UserNotFoundException;
import com.example.ticket_platform.repository.EventRepository;
import com.example.ticket_platform.repository.UserRepository;
import com.example.ticket_platform.services.EventService;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    @Override
    @Transactional
    public Event createEvent(UUID organizerId, CreateEventRequest request) {
        User organizer = userRepository.findById(organizerId)
            .orElseThrow(() -> new UserNotFoundException(
                String.format("User with ID '%s' not found", organizerId)));

        Event eventToCreate = new Event();

        List<TicketType> ticketTypesToCreate = request.ticketTypes() == null
            ? List.of()
            : request.ticketTypes().stream()
                .map(ticketType -> TicketType.builder()
                    .name(ticketType.name())
                    .price(ticketType.price())
                    .description(ticketType.description())
                    .totalAvailable(ticketType.totalAvailable())
                    .event(eventToCreate)
                    .build())
                .toList();

        eventToCreate.setName(request.name());
        eventToCreate.setStart(request.start());
        eventToCreate.setEnd(request.end());
        eventToCreate.setVenue(request.venue());
        eventToCreate.setSalesStart(request.salesStart());
        eventToCreate.setSalesEnd(request.salesEnd());
        eventToCreate.setStatus(request.status());
        eventToCreate.setOrganizer(organizer);
        eventToCreate.setTicketTypes(ticketTypesToCreate);

        return eventRepository.save(eventToCreate);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Event> listEventsForOrganizer(UUID organizerId, Pageable pageable) {
        return eventRepository.findByOrganizerId(organizerId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Event> getEventForOrganizer(UUID organizerId, UUID id) {
        return eventRepository.findByIdAndOrganizerId(id, organizerId);
    }

    @Override
    @Transactional
    public Event updateEventForOrganizer(UUID organizerId, UUID id, UpdateEventRequest request) {
        if (request.id() == null) {
            throw new EventUpdateException("Event ID cannot be null");
        }
        if (!id.equals(request.id())) {
            throw new EventUpdateException("Cannot update the ID of an event");
        }

        Event existingEvent = eventRepository.findByIdAndOrganizerId(id, organizerId)
            .orElseThrow(() -> new EventNotFoundException(
                String.format("Event with ID '%s' does not exist", id)));

        existingEvent.setName(request.name());
        existingEvent.setStart(request.start());
        existingEvent.setEnd(request.end());
        existingEvent.setVenue(request.venue());
        existingEvent.setSalesStart(request.salesStart());
        existingEvent.setSalesEnd(request.salesEnd());
        existingEvent.setStatus(request.status());

        List<UpdateTicketTypeRequest> requestedTicketTypes =
            request.ticketTypes() == null ? List.of() : request.ticketTypes();

        Set<UUID> requestTicketTypeIds = requestedTicketTypes.stream()
            .map(UpdateTicketTypeRequest::id)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        existingEvent.getTicketTypes()
            .removeIf(existingTicketType -> !requestTicketTypeIds.contains(existingTicketType.getId()));

        Map<UUID, TicketType> existingTicketTypesIndex = existingEvent.getTicketTypes().stream()
            .collect(Collectors.toMap(TicketType::getId, Function.identity()));

        for (UpdateTicketTypeRequest ticketType : requestedTicketTypes) {
            if (ticketType.id() == null) {
                TicketType ticketTypeToCreate = TicketType.builder()
                    .name(ticketType.name())
                    .price(ticketType.price())
                    .description(ticketType.description())
                    .totalAvailable(ticketType.totalAvailable())
                    .event(existingEvent)
                    .build();
                existingEvent.getTicketTypes().add(ticketTypeToCreate);
            } else if (existingTicketTypesIndex.containsKey(ticketType.id())) {
                TicketType existingTicketType = existingTicketTypesIndex.get(ticketType.id());
                existingTicketType.setName(ticketType.name());
                existingTicketType.setPrice(ticketType.price());
                existingTicketType.setDescription(ticketType.description());
                existingTicketType.setTotalAvailable(ticketType.totalAvailable());
            } else {
                throw new TicketTypeNotFoundException(
                    String.format("Ticket type with ID '%s' does not exist", ticketType.id()));
            }
        }

        return eventRepository.save(existingEvent);
    }

    @Override
    @Transactional
    public void deleteEventForOrganizer(UUID organizerId, UUID id) {
        getEventForOrganizer(organizerId, id).ifPresent(eventRepository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Event> listPublishedEvents(Pageable pageable) {
        return eventRepository.findByStatus(EventStatusEnum.PUBLISHED, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Event> searchPublishedEvents(String query, Pageable pageable) {
        return eventRepository.searchEvents(EventStatusEnum.PUBLISHED, query, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Event> getPublishedEvent(UUID id) {
        return eventRepository.findByIdAndStatus(id, EventStatusEnum.PUBLISHED);
    }

}
