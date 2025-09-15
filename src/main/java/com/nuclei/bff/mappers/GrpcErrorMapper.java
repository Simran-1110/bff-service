package com.nuclei.bff.mappers;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.function.BiFunction;

public final class GrpcErrorMapper {
  
  /**
   * Mapping from gRPC Status.Code to HTTP status and message transformer
   * Using immutable Map for O(1) lookup performance instead of switch-case O(n)
   */
  private static final Map<Status.Code, BiFunction<String, StatusRuntimeException, ResponseStatusException>> ERROR_MAPPING = 
      Map.of(
        Status.Code.INVALID_ARGUMENT, (msg, e) -> new ResponseStatusException(HttpStatus.BAD_REQUEST, msg, e),
        Status.Code.NOT_FOUND, (msg, e) -> new ResponseStatusException(HttpStatus.NOT_FOUND, msg, e),
        Status.Code.ALREADY_EXISTS, (msg, e) -> new ResponseStatusException(HttpStatus.CONFLICT, msg, e),
        Status.Code.FAILED_PRECONDITION, (msg, e) -> new ResponseStatusException(HttpStatus.PRECONDITION_FAILED, msg, e),
        Status.Code.ABORTED, (msg, e) -> new ResponseStatusException(HttpStatus.CONFLICT, "Version mismatch / aborted: " + msg, e),
        Status.Code.PERMISSION_DENIED, (msg, e) -> new ResponseStatusException(HttpStatus.FORBIDDEN, msg, e),
        Status.Code.UNAUTHENTICATED, (msg, e) -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, msg, e),
        Status.Code.UNAVAILABLE, (msg, e) -> new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, msg, e),
        Status.Code.DEADLINE_EXCEEDED, (msg, e) -> new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, msg, e)
      );

  /**
   * Default error handler for unmapped gRPC status codes
   */
  private static final BiFunction<String, StatusRuntimeException, ResponseStatusException> DEFAULT_ERROR_HANDLER = 
      (msg, e) -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, msg, e);

  private GrpcErrorMapper() {}

  /**
   * Maps gRPC StatusRuntimeException to Spring ResponseStatusException
   * Time Complexity: O(1) using HashMap lookup
   * 
   * @param e The gRPC StatusRuntimeException
   * @return ResponseStatusException with appropriate HTTP status
   */
  public static ResponseStatusException toHttp(final StatusRuntimeException e) {
    final Status.Code code = e.getStatus().getCode();
    final String message = e.getStatus().getDescription() != null ? e.getStatus().getDescription() : e.getMessage();
    
    return ERROR_MAPPING.getOrDefault(code, DEFAULT_ERROR_HANDLER).apply(message, e);
  }
}
