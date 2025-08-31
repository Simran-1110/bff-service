package com.nuclei.bff.grpc;

import com.nuclei.bff.ports.IUserService;
import com.nuclei.bff.dto.UserView;
import com.nuclei.bff.dto.LoginResult;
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
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserGrpcClient implements IUserService {

  private final ManagedChannel userChannel;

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
      
      CreateUserRequest.Builder builder = CreateUserRequest.newBuilder()
          .setFullName(in.getFullName())
          .setEmail(in.getEmail())
          .setPhone(in.getPhone())
          .setGender(Gender.valueOf(in.getGender()))
          .setRole(UserRole.valueOf(in.getRole()));
      
      if (in.getPassword() != null) {
        builder.setPassword(in.getPassword());
      }
      
      CreateUserResponse resp = stub().createUser(builder.build());
      log.debug("User created successfully via gRPC: {}", resp.getUser().getEmail());
      return UserView.from(resp.getUser());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error creating user: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public UserView getById(String id) {
    try {
      log.debug("Getting user by ID via gRPC: {}", id);
      GetUserByIdResponse resp = stub().getUserById(GetUserByIdRequest.newBuilder().setUserId(id).build());
      return UserView.from(resp.getUser());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error getting user by ID: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public UserView getByEmail(String email) {
    try {
      log.debug("Getting user by email via gRPC: {}", email);
      // Note: The proto doesn't have a getByEmail method, so we need to implement this differently
      // For now, we'll use the existing getById method, but this should be updated when the proto supports email search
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
      
      UpdateUserRequest.Builder builder = UpdateUserRequest.newBuilder()
          .setUserId(userId);
      
      if (in.getFullName() != null) builder.setFullName(in.getFullName());
      if (in.getPassword() != null) builder.setPassword(in.getPassword());
      if (in.getEmail() != null) builder.setEmail(in.getEmail());
      if (in.getPhone() != null) builder.setPhone(in.getPhone());
      if (in.getGender() != null) builder.setGender(Gender.valueOf(in.getGender()));
      if (in.getRole() != null) builder.setRole(UserRole.valueOf(in.getRole()));
      
      UpdateUserResponse resp = stub().updateUser(builder.build());
      log.debug("User updated successfully via gRPC: {}", userId);
      return UserView.from(resp.getUser());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error updating user: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public boolean delete(String userId) {
    try {
      log.debug("Deleting user via gRPC: {}", userId);
      DeleteUserResponse resp = stub().deleteUser(DeleteUserRequest.newBuilder().setUserId(userId).build());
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
      ListUsersRequest.Builder b = ListUsersRequest.newBuilder();
      if (page!=null) b.setPage(page);
      if (pageSize!=null) b.setPageSize(pageSize);
      if (role!=null) b.setRoleFilter(UserRole.valueOf(role));
      return stub().listUsers(b.build()).getUsersList().stream().map(UserView::from).collect(Collectors.toList());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error listing users: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public LoginResult login(String email, String password) {
    try {
      log.debug("User login via gRPC: {}", email);
      LoginResponse resp = stub().login(LoginRequest.newBuilder()
          .setEmail(email)
          .setPassword(password)
          .build());
      log.debug("User login successful via gRPC: {}", email);
      return new LoginResult(resp.getAccessToken(), resp.getUserId());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error during login: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }
}
