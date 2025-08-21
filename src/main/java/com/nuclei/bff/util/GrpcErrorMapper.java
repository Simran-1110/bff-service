package com.nuclei.bff.util;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class GrpcErrorMapper {
  private GrpcErrorMapper(){}

  public static ResponseStatusException toHttp(StatusRuntimeException e) {
    Status.Code c = e.getStatus().getCode();
    String msg = e.getStatus().getDescription()!=null?e.getStatus().getDescription():e.getMessage();
    switch (c) {
      case INVALID_ARGUMENT: return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg, e);
      case NOT_FOUND: return new ResponseStatusException(HttpStatus.NOT_FOUND, msg, e);
      case ALREADY_EXISTS: return new ResponseStatusException(HttpStatus.CONFLICT, msg, e);
      case FAILED_PRECONDITION: return new ResponseStatusException(HttpStatus.PRECONDITION_FAILED, msg, e);
      case ABORTED: return new ResponseStatusException(HttpStatus.CONFLICT, "Version mismatch / aborted: "+msg, e);
      case PERMISSION_DENIED: return new ResponseStatusException(HttpStatus.FORBIDDEN, msg, e);
      case UNAUTHENTICATED: return new ResponseStatusException(HttpStatus.UNAUTHORIZED, msg, e);
      case UNAVAILABLE: return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, msg, e);
      case DEADLINE_EXCEEDED: return new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, msg, e);
      default: return new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, msg, e);
    }
  }
}
