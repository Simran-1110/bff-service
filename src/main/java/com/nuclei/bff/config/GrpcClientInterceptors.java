package com.nuclei.bff.config;

import io.grpc.*;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
public class GrpcClientInterceptors {

  public static final Metadata.Key<String> HDR_CORRELATION_ID =
      Metadata.Key.of("x-correlation-id", Metadata.ASCII_STRING_MARSHALLER);
  public static final Metadata.Key<String> HDR_AUTHORIZATION =
      Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER);
  public static final Metadata.Key<String> HDR_USER_ID =
      Metadata.Key.of("user-id", Metadata.ASCII_STRING_MARSHALLER);

  @Bean
  public ClientInterceptor tracingAndAuthInterceptor() {
    return new ClientInterceptor() {
      @Override
      public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
          final MethodDescriptor<ReqT, RespT> method,
          final CallOptions callOptions,
          final Channel next
      ) {

        return new ForwardingClientCall.SimpleForwardingClientCall<ReqT, RespT>(
            next.newCall(method, callOptions)) {
          @Override
          public void start(final Listener<RespT> responseListener, final Metadata headers) {
            String correlationId = MDC.get("corrId");
            if (correlationId == null) {
              correlationId = UUID.randomUUID().toString();
              MDC.put("corrId", correlationId);
            }
            headers.put(HDR_CORRELATION_ID, correlationId);

            final String bearer = MDC.get("authz"); // set by controller from incoming request if present
            if (bearer != null) {
              headers.put(HDR_AUTHORIZATION, bearer);
            }

            final String userId = MDC.get("userId"); // set by controller from incoming request if present
            if (userId != null) {
              headers.put(HDR_USER_ID, userId);
            }

            super.start(responseListener, headers);
          }
        };
      }
    };
  }
}
