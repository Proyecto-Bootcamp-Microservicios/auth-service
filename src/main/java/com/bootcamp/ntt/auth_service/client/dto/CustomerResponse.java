package com.bootcamp.ntt.auth_service.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {
  private String id;
  private String userId;
  private String customerId;
  private String email;
  private String firstName;
  private String lastName;
  private String documentNumber;
  private String status;
  private Instant createdAt;
}
