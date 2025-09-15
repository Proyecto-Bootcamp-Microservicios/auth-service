package com.bootcamp.ntt.auth_service.dto;

import com.bootcamp.ntt.auth_service.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCreatedEvent {
  private String userId;
  private String username;
  private String email;
  private UserRole role;
  private Object customerData;
  private Instant timestamp;
}
