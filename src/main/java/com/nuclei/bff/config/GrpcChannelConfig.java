package com.nuclei.bff.config;

import io.grpc.ManagedChannel;
import io.grpc.Grpc;
import io.grpc.ClientInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
@Slf4j
public class GrpcChannelConfig {

  @Value("${clients.user.host:localhost}")
  private String userHost;

  @Value("${clients.user.port:9092}")
  private int userPort;

  @Value("${clients.product.host:localhost}")
  private String productHost;

  @Value("${clients.product.port:9091}")
  private int productPort;

  @Value("${clients.order.host:localhost}")
  private String orderHost;

  @Value("${clients.order.port:9093}")
  private int orderPort;

  @Autowired
  private ClientInterceptor tracingAndAuthInterceptor;

  private ManagedChannel channel(final String host,final int port, final String serviceName) {
    try {
      log.info("Creating gRPC channel for {} service at {}:{}", serviceName, host, port);
      
      final ManagedChannel channel = Grpc.newChannelBuilder(
          String.format("%s:%d", host, port), 
          io.grpc.InsecureChannelCredentials.create())
          .intercept(tracingAndAuthInterceptor)
          .keepAliveTime(30, TimeUnit.SECONDS)
          .keepAliveTimeout(10, TimeUnit.SECONDS)
          .idleTimeout(Duration.ofMinutes(5).toMillis(), TimeUnit.MILLISECONDS)
          .build();
      
      log.info("Successfully created gRPC channel for {} service: {}", serviceName, channel);
      return channel;
    } catch (final Exception e) {
      log.error("Failed to create gRPC channel for {} service at {}:{}. Error: {}", serviceName, host, port, e.getMessage(), e);
      throw new IllegalStateException("Failed to create gRPC channel for " + serviceName + " service", e);
    }
  }

  @Bean 
  public ManagedChannel userChannel() { 
    log.info("Creating userChannel bean...");
    final ManagedChannel channel = channel(userHost, userPort, "User");
    log.info("userChannel bean created: {}", channel);
    return channel;
  }
  
  @Bean 
  public ManagedChannel productChannel(){ 
    log.info("Creating productChannel bean...");
    final ManagedChannel channel = channel(productHost, productPort, "Product");
    log.info("productChannel bean created: {}", channel);
    return channel;
  }
  
  @Bean 
  public ManagedChannel orderChannel()  { 
    log.info("Creating orderChannel bean...");
    final ManagedChannel channel = channel(orderHost, orderPort, "Order");
    log.info("orderChannel bean created: {}", channel);
    return channel;
  }
}
