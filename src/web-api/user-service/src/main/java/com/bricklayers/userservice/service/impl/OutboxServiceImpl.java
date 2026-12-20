package com.bricklayers.userservice.service.impl;

import com.bricklayers.userservice.mapper.UserMapper;
import com.bricklayers.userservice.messaging.UserEvent;
import com.bricklayers.userservice.messaging.UserEventType;
import com.bricklayers.userservice.model.OutboxEvent;
import com.bricklayers.userservice.model.User;
import com.bricklayers.userservice.repository.OutboxEventRepository;
import com.bricklayers.userservice.service.OutboxService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  OutboxServiceImpl
  @version  1.0.0
  @since 12.12.2026
*/
@Service
@RequiredArgsConstructor
public class OutboxServiceImpl implements OutboxService {

    private static final String USER_AGGREGATE = "USER";

    private final OutboxEventRepository outboxEventRepository;
    private final UserMapper userMapper;
    private final JsonMapper jsonMapper;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void saveUserEvent(UserEventType eventType, User user) {
        Instant now = Instant.now();
        UserEvent event = new UserEvent(UUID.randomUUID(), eventType, UserEvent.CURRENT_VERSION, now,
                user.getId(), userMapper.toResponse(user));
        outboxEventRepository.save(OutboxEvent.builder()
                .id(event.eventId())
                .aggregateType(USER_AGGREGATE)
                .aggregateId(user.getId())
                .eventType(eventType.name())
                .payload(jsonMapper.writeValueAsString(event))
                .createdAt(now)
                .build());
    }
}
