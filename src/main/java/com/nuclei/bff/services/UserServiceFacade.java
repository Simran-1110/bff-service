package com.nuclei.bff.services;

import com.nuclei.bff.ports.IUserService;
import com.nuclei.bff.dto.UserView;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceFacade {

  private final IUserService IUserService;

  @Retry(name = "grpc-default")
  public UserView create(UserView in) { 
    log.debug("UserServiceFacade.create called with user: {}", in.getEmail());
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    log.debug("Calling IUserService.create for user: {}", in.getEmail());
    return IUserService.create(in);
  }

  @Retry(name = "grpc-default")
  public UserView getById(String id) { 
    log.debug("UserServiceFacade.getById called with id: {}", id);
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    return IUserService.getById(id);
  }

  @Retry(name = "grpc-default")
  public UserView getByEmail(String email) { 
    log.debug("UserServiceFacade.getByEmail called with email: {}", email);
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    return IUserService.getByEmail(email);
  }

  @Retry(name = "grpc-default")
  public UserView update(String email, UserView in) { 
    log.debug("UserServiceFacade.update called with email: {}", email);
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    return IUserService.update(email, in);
  }

  @Retry(name = "grpc-default")
  public boolean delete(String email) { 
    log.debug("UserServiceFacade.delete called with email: {}", email);
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    return IUserService.delete(email);
  }

  @Retry(name = "grpc-default")
  public List<UserView> list(Integer page, Integer size, String role) { 
    log.debug("UserServiceFacade.list called with page: {}, size: {}, role: {}", page, size, role);
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    return IUserService.list(page, size, role);
  }

  @Retry(name = "grpc-default")
  public String login(String email, String password) { 
    log.debug("UserServiceFacade.login called with email: {}", email);
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    return IUserService.login(email, password);
  }
}
