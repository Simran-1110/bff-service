package com.nuclei.bff.grpc;

import com.nuclei.bff.ports.IUserService;
import com.nuclei.bff.dto.UserView;
import com.nuclei.bff.dto.LoginResult;
import com.nuclei.bff.mappers.UserMapper;
import com.nuclei.bff.util.GrpcErrorMapper;
import com.nuclei.user.v1.messages.*;
import com.nuclei.user.v1.services.UserServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserGrpcClient implements IUserService {

  private final ManagedChannel userChannel;
  private final UserMapper userMapper;

  @PostConstruct
  public void init() {
    log.info("UserGrpcClient initialized with channel: {}", userChannel);
    if (userChannel == null) {
      log.error("UserGrpcClient: userChannel is null!");
    } else {
      log.info("UserGrpcClient: userChannel state: {}", userChannel);
    }
  }

  private UserServiceGrpc.UserServiceBlockingStub stub() {
    if (userChannel == null) {
      log.error("User channel is null - cannot create stub");
      throw new IllegalStateException("User gRPC channel is not available");
    }
    return UserServiceGrpc.newBlockingStub(userChannel);
  }

  @Override
  public UserView create(UserView in) {
    try {
      log.debug("Creating user via gRPC: {}", in.getEmail());
      
      CreateUserRequest request = userMapper.toCreateUserRequest(in);
      CreateUserResponse resp = stub().createUser(request);
      log.debug("User created successfully via gRPC: {}", resp.getUser().getEmail());
      return userMapper.toUserView(resp.getUser());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error creating user: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public UserView getById(String id) {
    try {
      log.debug("Getting user by ID via gRPC: {}", id);
      GetUserByIdRequest request = userMapper.toGetUserByIdRequest(id);
      GetUserByIdResponse resp = stub().getUserById(request);
      return userMapper.toUserView(resp.getUser());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error getting user by ID: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public UserView getByEmail(String email) {
    try {
      log.debug("Getting user by email via gRPC: {}", email);
      throw new UnsupportedOperationException("getByEmail not supported in current proto - use getById with userId instead");
    } catch (StatusRuntimeException e) {
      log.error("gRPC error getting user by email: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public UserView update(String userId, UserView in) {
    try {
      log.debug("Updating user via gRPC: {}", userId);
      
      UpdateUserRequest request = userMapper.toUpdateUserRequest(userId, in);
      UpdateUserResponse resp = stub().updateUser(request);
      log.debug("User updated successfully via gRPC: {}", userId);
      return userMapper.toUserView(resp.getUser());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error updating user: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public boolean delete(String userId) {
    try {
      log.debug("Deleting user via gRPC: {}", userId);
      DeleteUserRequest request = userMapper.toDeleteUserRequest(userId);
      DeleteUserResponse resp = stub().deleteUser(request);
      log.debug("User deleted successfully via gRPC: {}", userId);
      return resp.getSuccess();
    } catch (StatusRuntimeException e) {
      log.error("gRPC error deleting user: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public List<UserView> list(Integer page, Integer pageSize, String role) {
    try {
      log.debug("Listing users via gRPC: page={}, pageSize={}, role={}", page, pageSize, role);
      ListUsersRequest request = userMapper.toListUsersRequest(page, pageSize, role);
      return userMapper.toUserViewList(stub().listUsers(request).getUsersList());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error listing users: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public LoginResult login(String email, String password) {
    try {
      log.debug("User login via gRPC: {}", email);
      LoginRequest request = userMapper.toLoginRequest(email, password);
      LoginResponse resp = stub().login(request);
      log.debug("User login successful via gRPC: {}", email);
      return new LoginResult(resp.getAccessToken(), resp.getUserId());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error during login: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }
}
