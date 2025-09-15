package com.nuclei.bff.errors;

import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import javax.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @Value public static class ApiError {
    public String timestamp;
    public int status;
    public String error;
    public String message;
    public String path;
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleValidation(final MethodArgumentNotValidException e,
                                                   final HttpServletRequest req) {
    final String msg = e.getBindingResult().getFieldErrors().stream()
        .map(fe -> fe.getField()+": "+fe.getDefaultMessage())
        .collect(Collectors.joining("; "));
    return ResponseEntity.badRequest().body(
        new ApiError(Instant.now().toString(),
            400,
            "Bad Request",
            msg,
            req.getRequestURI())
    );
  }

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ApiError> handleRse(final ResponseStatusException e,
                                            final HttpServletRequest req) {
    log.warn("RSE: {}", e.getReason());
    return ResponseEntity.status(e.getStatus()).body(
        new ApiError(Instant.now().toString(),
            e.getStatus().value(),
            e.getStatus().getReasonPhrase(),
            e.getReason(),
            req.getRequestURI())
    );
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleAll(final Exception e,
                                            final HttpServletRequest req) {
    log.error("Unhandled", e);
    return ResponseEntity.status(500).body(
        new ApiError(Instant.now().toString(),
            500,
            "Internal Server Error",
            "Unexpected error",
            req.getRequestURI())
    );
  }
}
