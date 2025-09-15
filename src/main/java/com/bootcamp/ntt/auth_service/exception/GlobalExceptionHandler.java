package com.bootcamp.ntt.auth_service.exception;


import com.bootcamp.ntt.auth_service.model.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler(AuthenticationException.class)
  public Mono<ResponseEntity<ErrorResponse>> handleAuthenticationException(AuthenticationException ex) {
    log.warn("Authentication error: {}", ex.getMessage());

    ErrorResponse errorResponse = new ErrorResponse();
    errorResponse.setCode("AUTHENTICATION_ERROR");
    errorResponse.setMessage(ex.getMessage());
    errorResponse.setTimestamp(OffsetDateTime.now());

    return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse));
  }

  @ExceptionHandler(UserAlreadyExistsException.class)
  public Mono<ResponseEntity<ErrorResponse>> handleUserAlreadyExistsException(UserAlreadyExistsException ex) {
    log.warn("User already exists: {}", ex.getMessage());

    ErrorResponse errorResponse = new ErrorResponse();
    errorResponse.setCode("USER_ALREADY_EXISTS");
    errorResponse.setMessage(ex.getMessage());
    errorResponse.setTimestamp(OffsetDateTime.now());

    return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse));
  }

  @ExceptionHandler(ValidationException.class)
  public Mono<ResponseEntity<ErrorResponse>> handleValidationException(ValidationException ex) {
    log.warn("Validation error: {}", ex.getMessage());

    ErrorResponse errorResponse = new ErrorResponse();
    errorResponse.setCode("VALIDATION_ERROR");
    errorResponse.setMessage(ex.getMessage());
    errorResponse.setTimestamp(OffsetDateTime.now());

    return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse));
  }

  @ExceptionHandler(WebExchangeBindException.class)
  public Mono<ResponseEntity<ErrorResponse>> handleValidationException(WebExchangeBindException ex) {
    log.warn("Request validation error: {}", ex.getMessage());

    ErrorResponse errorResponse = new ErrorResponse();
    errorResponse.setCode("INVALID_REQUEST");
    errorResponse.setMessage("Invalid request parameters");
    errorResponse.setTimestamp(OffsetDateTime.now());
    // errorResponse.setDetails(ex.getBindingResult().getAllErrors());

    return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse));
  }

  @ExceptionHandler(Exception.class)
  public Mono<ResponseEntity<ErrorResponse>> handleGenericException(Exception ex) {
    log.error("Unexpected error: {}", ex.getMessage(), ex);

    ErrorResponse errorResponse = new ErrorResponse();
    errorResponse.setCode("INTERNAL_ERROR");
    errorResponse.setMessage("An unexpected error occurred");
    errorResponse.setTimestamp(OffsetDateTime.now());

    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse));
  }

}
