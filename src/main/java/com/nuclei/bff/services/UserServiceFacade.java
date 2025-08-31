package com.nuclei.bff.services;

import com.nuclei.bff.ports.IUserService;
import com.nuclei.bff.dto.UserView;
import com.nuclei.bff.dto.LoginResult;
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
  private final ICacheService cacheService;

  @Retry(name = "grpc-default")
  public UserView create(UserView in) { 
    log.debug("UserServiceFacade.create called with user: {}", in.getEmail());
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    log.debug("Calling IUserService.create for user: {}", in.getEmail());
    UserView created = IUserService.create(in);
    
    // Cache the newly created user
    if (created != null && created.getUserId() != null) {
      cacheService.setUser(created.getUserId(), created);
      // Invalidate user lists as they might have changed
      cacheService.invalidateUserLists();
    }
    
    return created;
  }

  @Retry(name = "grpc-default")
  public UserView getById(String id) { 
    log.debug("UserServiceFacade.getById called with id: {}", id);
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    
    // Try to get from cache first
    UserView cached = cacheService.getUser(id);
    if (cached != null) {
      log.debug("User cache hit for ID: {}", id);
      return cached;
    }
    
    // If not in cache, get from service
    log.debug("User cache miss for ID: {}", id);
    UserView user = IUserService.getById(id);
    
    // Cache the result if found
    if (user != null) {
      cacheService.setUser(id, user);
    }
    
    return user;
  }

  @Retry(name = "grpc-default")
  public UserView getByEmail(String email) { 
    log.debug("UserServiceFacade.getByEmail called with email: {}", email);
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    
    // For email-based lookup, we need to get from service first
    // Then cache by userId if found
    UserView user = IUserService.getByEmail(email);
    
    // Cache the result if found
    if (user != null && user.getUserId() != null) {
      cacheService.setUser(user.getUserId(), user);
    }
    
    return user;
  }

  @Retry(name = "grpc-default")
  public UserView update(String userId, UserView in) { 
    log.debug("UserServiceFacade.update called with userId: {}", userId);
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    
    UserView updated = IUserService.update(userId, in);
    
    // Update cache with new data
    if (updated != null) {
      cacheService.setUser(userId, updated);
      // Invalidate user lists as they might have changed
      cacheService.invalidateUserLists();
    }
    
    return updated;
  }

  @Retry(name = "grpc-default")
  public boolean delete(String userId) { 
    log.debug("UserServiceFacade.delete called with userId: {}", userId);
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    
    boolean deleted = IUserService.delete(userId);
    
    // Remove from cache if deletion was successful
    if (deleted) {
      cacheService.invalidateUser(userId);
    }
    
    return deleted;
  }

  @Retry(name = "grpc-default")
  public List<UserView> list(Integer page, Integer size, String role) { 
    log.debug("UserServiceFacade.list called with page: {}, size: {}, role: {}", page, size, role);
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    
    // Create cache key based on parameters
    String cacheKey = String.format("page_%d_size_%d_role_%s", 
        page != null ? page : 1, 
        size != null ? size : 20, 
        role != null ? role : "all");
    
    // Try to get from cache first
    List<UserView> cached = cacheService.getUserList(cacheKey);
    if (cached != null) {
      log.debug("User list cache hit for key: {}", cacheKey);
      return cached;
    }
    
    // If not in cache, get from service
    log.debug("User list cache miss for key: {}", cacheKey);
    List<UserView> users = IUserService.list(page, size, role);
    
    // Cache the result if found
    if (users != null && !users.isEmpty()) {
      cacheService.setUserList(cacheKey, users);
    }
    
    return users;
  }

  @Retry(name = "grpc-default")
  public LoginResult login(String email, String password) { 
    log.debug("UserServiceFacade.login called with email: {}", email);
    if (IUserService == null) {
      log.error("IUserService is null - dependency injection failed");
      throw new IllegalStateException("IUserService dependency is not available");
    }
    
    // Login should not be cached for security reasons
    return IUserService.login(email, password);
  }
}
