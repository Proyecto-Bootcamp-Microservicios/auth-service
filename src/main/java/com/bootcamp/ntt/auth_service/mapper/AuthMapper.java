package com.bootcamp.ntt.auth_service.mapper;

import com.bootcamp.ntt.auth_service.entity.AuthUser;
import com.bootcamp.ntt.auth_service.model.AuthResponse;
import org.springframework.stereotype.Component;

import java.time.ZoneOffset;

@Component
public class AuthMapper {
  public AuthResponse toAuthResponse(AuthUser user, String token, String customerId) {
    if (user == null) {
      return null;
    }

    AuthResponse response = new AuthResponse();
    response.setToken(token);
    response.setTokenType("Bearer");
    response.expiresIn(86400L); // 24 horas
    response.setUserId(user.getId());
    response.setUsername(user.getUsername());
    response.setCustomerId(customerId);
    response.setRole(AuthResponse.RoleEnum.valueOf(user.getRole().name()));
    return response;
  }
}
