package com.example.ticket_platform.services;

import com.example.ticket_platform.config.RedisConfig;
import com.example.ticket_platform.domain.dtos.GetPublishedEventDetailsResponseDto;
import com.example.ticket_platform.mappers.EventMapper;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PublishedEventCacheService {

  private final EventService eventService;
  private final EventMapper eventMapper;

  @Cacheable(
      value = RedisConfig.PUBLISHED_EVENT_DETAILS_CACHE,
      key = "#eventId",
      unless = "#result == null")
  public GetPublishedEventDetailsResponseDto getPublishedEventDetails(UUID eventId) {
    log.info("Cache MISS for publishedEventDetails::{} - fetching from PostgreSQL", eventId);
    return eventService.getPublishedEvent(eventId)
        .map(eventMapper::toGetPublishedEventDetailsResponseDto)
        .orElse(null);
  }

  @CacheEvict(value = RedisConfig.PUBLISHED_EVENT_DETAILS_CACHE, key = "#eventId")
  public void evictPublishedEventDetails(UUID eventId) {
    log.info("Evicted publishedEventDetails::{} from Redis", eventId);
  }
}
