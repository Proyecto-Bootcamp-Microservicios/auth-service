package com.bootcamp.ntt.auth_service.service.Impl;

import com.bootcamp.ntt.auth_service.entity.AuthUser;
import com.bootcamp.ntt.auth_service.enums.UserRole;
import com.bootcamp.ntt.auth_service.exception.AuthenticationException;
import com.bootcamp.ntt.auth_service.messaging.MessageProducer;
import com.bootcamp.ntt.auth_service.model.LoginRequest;
import com.bootcamp.ntt.auth_service.model.RegistrationRequest;
import com.bootcamp.ntt.auth_service.repository.AuthUserRepository;
import com.bootcamp.ntt.auth_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
  private final AuthUserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final MessageProducer messageProducer;

  @Override
  public Mono<AuthUser> authenticate(LoginRequest request) {
    log.info("Attempting authentication for username: {}", request.getUsername());

    return userRepository.findByUsername(request.getUsername())
      .switchIfEmpty(Mono.defer(() -> {
        log.error("User not found: {}", request.getUsername());
        return Mono.error(new AuthenticationException("Invalid credentials"));
      }))
      .flatMap(user -> {
        if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
          log.info("Authentication successful for username: {}", request.getUsername());
          return Mono.just(user);
        }
        log.error("Authentication failed for username: {}", request.getUsername());
        return Mono.error(new AuthenticationException("Invalid credentials"));
      });
  }

  @Override
  public Mono<AuthUser> registerUser(RegistrationRequest request) {
    log.info("Registering new user with username: {}", request.getUsername());

    return userRepository.findByUsername(request.getUsername())
      .flatMap(existing -> {
        log.warn("Registration failed: user {} already exists", request.getUsername());
        return Mono.error(new AuthenticationException("User already exists"));
      })
      .switchIfEmpty(Mono.defer(() -> {
        AuthUser user = AuthUser.builder()
          .username(request.getUsername())
          .password(passwordEncoder.encode(request.getPassword()))
          .email(request.getEmail())
          .role(UserRole.valueOf("ROLE_" + request.getCustomerType()))
          .active(false)
          .status("PENDING")
          .createdAt(Instant.now())
          .build();

        log.debug("Creating user entity for username: {}", user.getUsername());
        return userRepository.save(user)
          .doOnSuccess(saved -> {
            log.info("User {} registered successfully with status PENDING", saved.getUsername());
            // Publicar evento para crear el customer
            try {
              messageProducer.publishUserCreatedEvent(saved, request.getCustomerData());
            } catch (Exception e) {
              log.error("Failed to send user created event: {}", e.getMessage());
              // Marcar como fallido si no se puede enviar el evento
              this.updateUserStatus(saved.getId(), "FAILED").subscribe();
            }
          });
      }))
      .cast(AuthUser.class);
  }
  public Mono<AuthUser> updateUserStatus(String userId, String status) {
    return userRepository.findById(userId)
      .flatMap(user -> {
        user.setStatus(status);
        if ("ACTIVE".equals(status)) {
          user.setActive(true);
        }
        return userRepository.save(user);
      });
  }
}
