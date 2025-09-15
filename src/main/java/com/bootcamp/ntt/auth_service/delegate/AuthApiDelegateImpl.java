package com.bootcamp.ntt.auth_service.delegate;

import com.bootcamp.ntt.auth_service.api.AuthApiDelegate;
import com.bootcamp.ntt.auth_service.client.CustomerServiceClient;
import com.bootcamp.ntt.auth_service.mapper.AuthMapper;
import com.bootcamp.ntt.auth_service.messaging.MessageProducer;
import com.bootcamp.ntt.auth_service.model.AuthResponse;
import com.bootcamp.ntt.auth_service.model.LoginRequest;
import com.bootcamp.ntt.auth_service.model.RegistrationRequest;
import com.bootcamp.ntt.auth_service.model.RegistrationResponse;
import com.bootcamp.ntt.auth_service.service.AuthService;
import com.bootcamp.ntt.auth_service.utils.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthApiDelegateImpl implements AuthApiDelegate {

  private final AuthService authService;
  private final JwtTokenUtil jwtTokenUtil;
  private final CustomerServiceClient customerServiceClient;
  private final AuthMapper authMapper;

  @Override
  public Mono<ResponseEntity<AuthResponse>> login(Mono<LoginRequest> loginRequest, ServerWebExchange exchange) {
    log.info("Login request received");

    return loginRequest
      .flatMap(authService::authenticate)
      .flatMap(user -> customerServiceClient.getCustomerIdForUser(user)
        .map(customerResponse -> {
          String token = jwtTokenUtil.generateToken(user, customerResponse.getCustomerId());
          return authMapper.toAuthResponse(user, token, customerResponse.getCustomerId());
        }))
      .map(ResponseEntity::ok)
      .onErrorResume(e -> {
        log.error("Login failed: {}", e.getMessage());
        return Mono.error(e);
      });
  }

  @Override
  public Mono<ResponseEntity<RegistrationResponse>> register(Mono<RegistrationRequest> registrationRequest, ServerWebExchange exchange) {
    log.info("Registration request received");

    return registrationRequest
      .flatMap(authService::registerUser)
      .map(user -> ResponseEntity.accepted()
            .body(new RegistrationResponse()
              .message("Registration in process")
              .userId(user.getId())
              .username(user.getUsername())
              .timestamp(OffsetDateTime.now())))
      .onErrorResume(e -> {
        log.error("Registration failed: {}", e.getMessage());
        return Mono.error(e);
      });
  }
}
