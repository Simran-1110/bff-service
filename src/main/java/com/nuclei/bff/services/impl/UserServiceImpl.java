package com.nuclei.bff.services.impl;

import com.nuclei.bff.dto.UserDto;
import com.nuclei.bff.services.IUserService;
import com.nuclei.bff.dto.LoginResultDto;
import com.nuclei.bff.dto.AddressDto;
import com.nuclei.bff.services.ICacheService;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class UserServiceImpl {

  private static final String GRPC_DEFAULT_RETRY = "grpc-default";
  private static final String ALL_FILTER = "all";
  private static final String USER_SERVICE_NULL_ERROR = "UserService dependency injection failed";
  private static final String USER_SERVICE_DEPENDENCY_ERROR = "UserService dependency is not available";

  private final IUserService userService;
  private final ICacheService cacheService;

  public UserServiceImpl(final IUserService userService, final ICacheService cacheService) {
    this.userService = userService;
    this.cacheService = cacheService;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public UserDto create(final UserDto in) {
    log.debug("UserServiceImpl.create called with user: {}", in.getEmail());
    if (userService == null) {
      log.error(USER_SERVICE_NULL_ERROR);
      throw new IllegalStateException(USER_SERVICE_DEPENDENCY_ERROR);
    }
    log.debug("Calling IUserService.create for user: {}", in.getEmail());
    final UserDto created = userService.create(in);
    
    // Cache the newly created user
    if (created != null && created.getUserId() != null) {
      cacheService.setUser(created.getUserId(), created);
      // Invalidate user lists as they might have changed
      cacheService.invalidateUserLists();
    }
    
    return created;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public UserDto getById(final String id) {
    log.debug("UserServiceImpl.getById called with id: {}", id);
    if (userService == null) {
      log.error(USER_SERVICE_NULL_ERROR);
      throw new IllegalStateException(USER_SERVICE_DEPENDENCY_ERROR);
    }
    
    // Try to get from cache first
    final UserDto cached = cacheService.getUser(id);
    if (cached != null) {
      log.debug("User cache hit for ID: {}", id);
      return cached;
    }
    
    // If not in cache, get from service
    log.debug("User cache miss for ID: {}", id);
    final UserDto user = userService.getById(id);
    
    // Cache the result if found
    if (user != null) {
      cacheService.setUser(id, user);
    }
    
    return user;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public UserDto getByEmail(final String email) {
    log.debug("UserServiceImpl.getByEmail called with email: {}", email);
    if (userService == null) {
      log.error(USER_SERVICE_NULL_ERROR);
      throw new IllegalStateException(USER_SERVICE_DEPENDENCY_ERROR);
    }
    
    // For email-based lookup, we need to get from service first
    // Then cache by userId if found
    final UserDto user = userService.getByEmail(email);
    
    // Cache the result if found
    if (user != null && user.getUserId() != null) {
      cacheService.setUser(user.getUserId(), user);
    }
    
    return user;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public UserDto update(final String userId, final UserDto in) {
    log.debug("UserServiceImpl.update called with userId: {}", userId);
    if (userService == null) {
      log.error(USER_SERVICE_NULL_ERROR);
      throw new IllegalStateException(USER_SERVICE_DEPENDENCY_ERROR);
    }
    
    final UserDto updated = userService.update(userId, in);
    
    // Update cache with new data
    if (updated != null) {
      cacheService.setUser(userId, updated);
      // Invalidate user lists as they might have changed
      cacheService.invalidateUserLists();
    }
    
    return updated;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public boolean delete(final String userId) { 
    log.debug("UserServiceImpl.delete called with userId: {}", userId);
    if (userService == null) {
      log.error(USER_SERVICE_NULL_ERROR);
      throw new IllegalStateException(USER_SERVICE_DEPENDENCY_ERROR);
    }
    
    final boolean deleted = userService.delete(userId);
    
    // Remove from cache if deletion was successful
    if (deleted) {
      cacheService.invalidateUser(userId);
    }
    
    return deleted;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public List<UserDto> list(final Integer page, final Integer size, final String role) {
    log.debug("UserServiceImpl.list called with page: {}, size: {}, role: {}", page, size, role);
    if (userService == null) {
      log.error(USER_SERVICE_NULL_ERROR);
      throw new IllegalStateException(USER_SERVICE_DEPENDENCY_ERROR);
    }
    
    // Create cache key based on parameters
    final String cacheKey = String.format("page_%d_size_%d_role_%s", 
        page != null ? page : 1, 
        size != null ? size : 20, 
        role != null ? role : ALL_FILTER);
    
    // Try to get from cache first
    final List<UserDto> cached = cacheService.getUserList(cacheKey);
    if (cached != null) {
      log.debug("User list cache hit for key: {}", cacheKey);
      return cached;
    }
    
    // If not in cache, get from service
    log.debug("User list cache miss for key: {}", cacheKey);
    final List<UserDto> users = userService.list(page, size, role);
    
    // Cache the result if found and not empty
    if (users != null && !users.isEmpty()) {
      cacheService.setUserList(cacheKey, users);
    } else {
      log.debug("Not caching empty user list for key: {}", cacheKey);
    }
    
    return users;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public LoginResultDto login(final String email, final String password) {
    log.debug("UserServiceImpl.login called with email: {}", email);
    if (userService == null) {
      log.error(USER_SERVICE_NULL_ERROR);
      throw new IllegalStateException(USER_SERVICE_DEPENDENCY_ERROR);
    }
    
    // Login should not be cached for security reasons
    return userService.login(email, password);
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public AddressDto addAddressToUser(final String userId, final AddressDto address) {
    log.debug("UserServiceImpl.addAddressToUser called with userId: {}", userId);
    if (userService == null) {
      log.error(USER_SERVICE_NULL_ERROR);
      throw new IllegalStateException(USER_SERVICE_DEPENDENCY_ERROR);
    }
    
    final AddressDto addedAddress = userService.addAddressToUser(userId, address);
    
    // Invalidate user cache as the user now has a new address
    if (addedAddress != null) {
      cacheService.invalidateUser(userId);
      log.info("Invalidated user cache after adding address for userId: {}", userId);
    }
    
    return addedAddress;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public List<AddressDto> listAddressesByUser(final String userId) {
    log.debug("UserServiceImpl.listAddressesByUser called with userId: {}", userId);
    if (userService == null) {
      log.error(USER_SERVICE_NULL_ERROR);
      throw new IllegalStateException(USER_SERVICE_DEPENDENCY_ERROR);
    }
    
    // Address lists are not cached as they are typically small and change frequently
    // This ensures we always get the most up-to-date address information
    return userService.listAddressesByUser(userId);
  }
}
