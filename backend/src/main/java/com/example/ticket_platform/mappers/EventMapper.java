package com.example.ticket_platform.mappers;

import com.example.ticket_platform.domain.CreateEventRequest;
import com.example.ticket_platform.domain.CreateTicketTypeRequest;
import com.example.ticket_platform.domain.UpdateEventRequest;
import com.example.ticket_platform.domain.UpdateTicketTypeRequest;

import com.example.ticket_platform.domain.dtos.CreateEventRequestDto;
import com.example.ticket_platform.domain.dtos.CreateEventResponseDto;
import com.example.ticket_platform.domain.dtos.CreateTicketTypeRequestDto;
import com.example.ticket_platform.domain.dtos.GetEventDetailsResponseDto;
import com.example.ticket_platform.domain.dtos.GetEventDetailsTicketTypesResponseDto;
import com.example.ticket_platform.domain.dtos.GetPublishedEventDetailsResponseDto;
import com.example.ticket_platform.domain.dtos.GetPublishedEventDetailsTicketTypesResponseDto;
import com.example.ticket_platform.domain.dtos.ListEventResponseDto;
import com.example.ticket_platform.domain.dtos.ListEventTicketTypeResponseDto;
import com.example.ticket_platform.domain.dtos.ListPublishedEventResponseDto;
import com.example.ticket_platform.domain.dtos.UpdateEventRequestDto;
import com.example.ticket_platform.domain.dtos.UpdateEventResponseDto;
import com.example.ticket_platform.domain.dtos.UpdateTicketTypeRequestDto;
import com.example.ticket_platform.domain.dtos.UpdateTicketTypeResponseDto;
import com.example.ticket_platform.domain.entities.Event;
import com.example.ticket_platform.domain.entities.TicketType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface EventMapper {
    CreateEventRequest fromDto(CreateEventRequestDto dto);
    CreateTicketTypeRequest fromDto(CreateTicketTypeRequestDto dto);
    CreateEventResponseDto toDto(Event event);
    ListEventTicketTypeResponseDto toListEventTicketTypeResponseDto(TicketType ticketType);
    ListEventResponseDto toListEventResponseDto(Event event);
    GetEventDetailsTicketTypesResponseDto toGetEventDetailsTicketTypesResponseDto(TicketType ticketType);
    GetEventDetailsResponseDto toGetEventDetailsResponseDto(Event event);
    UpdateTicketTypeRequest fromDto(UpdateTicketTypeRequestDto dto);
    UpdateEventRequest fromDto(UpdateEventRequestDto dto);
    UpdateTicketTypeResponseDto toUpdateTicketTypeResponseDto(TicketType ticketType);
    UpdateEventResponseDto toUpdateEventResponseDto(Event event);
    ListPublishedEventResponseDto toListPublishedEventResponseDto(Event event);
    GetPublishedEventDetailsTicketTypesResponseDto toGetPublishedEventDetailsTicketTypesResponseDto(TicketType ticketType);
    GetPublishedEventDetailsResponseDto toGetPublishedEventDetailsResponseDto(Event event);
}
