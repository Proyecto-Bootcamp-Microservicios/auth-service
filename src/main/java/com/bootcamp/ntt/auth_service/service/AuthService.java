package com.bootcamp.ntt.auth_service.service;

import com.bootcamp.ntt.auth_service.entity.AuthUser;
import com.bootcamp.ntt.auth_service.model.LoginRequest;
import com.bootcamp.ntt.auth_service.model.RegistrationRequest;
import reactor.core.publisher.Mono;

public interface AuthService {
  Mono<AuthUser> authenticate(LoginRequest loginRequest);
  Mono<AuthUser> registerUser(RegistrationRequest request);
}
