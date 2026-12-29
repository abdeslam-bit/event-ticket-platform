package com.example.ticket_platform.services.impl;

import com.example.ticket_platform.domain.CreateEventRequest;
import com.example.ticket_platform.domain.entities.Event;
import com.example.ticket_platform.domain.entities.EventStatusEnum;
import com.example.ticket_platform.domain.entities.TicketType;
import com.example.ticket_platform.domain.entities.User;
import com.example.ticket_platform.exceptions.UserNotFoundException;
import com.example.ticket_platform.repository.EventRepository;
import com.example.ticket_platform.repository.UserRepository;
import com.example.ticket_platform.services.EventService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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
