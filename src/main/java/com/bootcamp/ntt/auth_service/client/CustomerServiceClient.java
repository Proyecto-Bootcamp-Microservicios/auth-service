package com.bootcamp.ntt.auth_service.client;

import com.bootcamp.ntt.auth_service.client.dto.CustomerResponse;
import com.bootcamp.ntt.auth_service.entity.AuthUser;
import com.bootcamp.ntt.auth_service.exception.CustomerNotFoundException;
import com.bootcamp.ntt.auth_service.exception.CustomerServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class CustomerServiceClient {

  private final WebClient webClient;

  @Value("${services.customer.base-url:http://localhost:8081}")
  private String customerServiceUrl;

  public Mono<CustomerResponse> getCustomerIdForUser(AuthUser user) {
    log.debug("Fetching customer for user with ID: {}", user.getId());

    return webClient
      .get()
      .uri(customerServiceUrl + "/users/{userId}/customer", user.getId())
      .retrieve()
      .onStatus(HttpStatus::is4xxClientError, response -> {
        log.warn("Customer not found: {}", user.getId());
        return Mono.error(new CustomerNotFoundException("Customer not found: " + user.getId()));
      })
      .onStatus(HttpStatus::is5xxServerError, response -> {
        log.error("Customer service error for user: {}", user.getId());
        return Mono.error(new CustomerServiceException("Error communicating with customer service"));
      })
      .bodyToMono(CustomerResponse.class)
      .doOnSuccess(response -> log.debug("Customer retrieved for ID: {}", user.getId()))
      .doOnError(error -> log.error("Error fetching customer: {}", error.getMessage()));
  }
}
