package com.example.ticket_platform.services;

import java.util.UUID;

import com.example.ticket_platform.domain.CreateEventRequest;
import com.example.ticket_platform.domain.entities.Event;

public interface EventService {
    Event createEvent(UUID organizerId, CreateEventRequest request);
}
