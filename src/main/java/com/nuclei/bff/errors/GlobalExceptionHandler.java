package com.nuclei.bff.errors;

import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @Value static class ApiError {
    String timestamp;
    int status;
    String error;
    String message;
    String path;
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException e, javax.servlet.http.HttpServletRequest req) {
    String msg = e.getBindingResult().getFieldErrors().stream()
        .map(fe -> fe.getField()+": "+fe.getDefaultMessage())
        .collect(Collectors.joining("; "));
    return ResponseEntity.badRequest().body(new ApiError(Instant.now().toString(), 400, "Bad Request", msg, req.getRequestURI()));
  }

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ApiError> handleRse(ResponseStatusException e, javax.servlet.http.HttpServletRequest req) {
    log.warn("RSE: {}", e.getReason());
    return ResponseEntity.status(e.getStatus()).body(new ApiError(Instant.now().toString(), e.getStatus().value(),
        e.getStatus().getReasonPhrase(), e.getReason(), req.getRequestURI()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleAll(Exception e, javax.servlet.http.HttpServletRequest req) {
    log.error("Unhandled", e);
    return ResponseEntity.status(500).body(new ApiError(Instant.now().toString(), 500, "Internal Server Error", "Unexpected error", req.getRequestURI()));
  }
}
