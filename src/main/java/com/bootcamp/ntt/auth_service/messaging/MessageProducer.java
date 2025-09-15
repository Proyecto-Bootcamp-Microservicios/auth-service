package com.bootcamp.ntt.auth_service.messaging;

import com.bootcamp.ntt.auth_service.dto.UserCreatedEvent;
import com.bootcamp.ntt.auth_service.entity.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class MessageProducer {

  private final KafkaTemplate<String, Object> kafkaTemplate;

  public void publishUserCreatedEvent(AuthUser user, Object customerData) {
    UserCreatedEvent event = UserCreatedEvent.builder()
      .userId(user.getId())
      .username(user.getUsername())
      .email(user.getEmail())
      .role(user.getRole())
      .customerData(customerData)
      .timestamp(Instant.now())
      .build();

    kafkaTemplate.send("user-created-events", event.getUserId(), event);
  }
}
