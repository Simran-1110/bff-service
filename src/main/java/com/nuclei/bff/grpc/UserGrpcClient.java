package com.nuclei.bff.grpc;

import com.nuclei.bff.dto.AddressDto;
import com.nuclei.bff.dto.UserDto;
import com.nuclei.bff.services.IUserService;
import com.nuclei.bff.dto.LoginResultDto;
import com.nuclei.bff.mappers.UserMapper;
import com.nuclei.bff.mappers.GrpcErrorMapper;
import com.nuclei.user.v1.messages.AddAddressToUserRequest;
import com.nuclei.user.v1.messages.AddAddressToUserResponse;
import com.nuclei.user.v1.messages.CreateUserRequest;
import com.nuclei.user.v1.messages.CreateUserResponse;
import com.nuclei.user.v1.messages.DeleteUserRequest;
import com.nuclei.user.v1.messages.DeleteUserResponse;
import com.nuclei.user.v1.messages.GetUserByIdRequest;
import com.nuclei.user.v1.messages.GetUserByIdResponse;
import com.nuclei.user.v1.messages.ListAddressesByUserRequest;
import com.nuclei.user.v1.messages.ListAddressesByUserResponse;
import com.nuclei.user.v1.messages.ListUsersRequest;
import com.nuclei.user.v1.messages.LoginRequest;
import com.nuclei.user.v1.messages.LoginResponse;
import com.nuclei.user.v1.messages.UpdateUserRequest;
import com.nuclei.user.v1.messages.UpdateUserResponse;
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
  public UserDto create(final UserDto in) {
    try {
      log.debug("Creating user via gRPC: {}", in.getEmail());
      
      final CreateUserRequest request = userMapper.toCreateUserRequest(in);
      final CreateUserResponse resp = stub().createUser(request);
      log.debug("User created successfully via gRPC: {}", resp.getUser().getEmail());
      return userMapper.toUserView(resp.getUser());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error creating user: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public UserDto getById(final String id) {
    try {
      log.debug("Getting user by ID via gRPC: {}", id);
      final GetUserByIdRequest request = userMapper.toGetUserByIdRequest(id);
      final GetUserByIdResponse resp = stub().getUserById(request);
      return userMapper.toUserView(resp.getUser());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error getting user by ID: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public UserDto getByEmail(final String email) {
    try {
      log.debug("Getting user by email via gRPC: {}", email);
      throw new UnsupportedOperationException("getByEmail not supported in current proto - use getById with userId instead");
    } catch (StatusRuntimeException e) {
      log.error("gRPC error getting user by email: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public UserDto update(final String userId, final UserDto in) {
    try {
      log.debug("Updating user via gRPC: {}", userId);
      
      final UpdateUserRequest request = userMapper.toUpdateUserRequest(userId, in);
      final UpdateUserResponse resp = stub().updateUser(request);
      log.debug("User updated successfully via gRPC: {}", userId);
      return userMapper.toUserView(resp.getUser());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error updating user: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public boolean delete(final String userId) {
    try {
      log.debug("Deleting user via gRPC: {}", userId);
      final DeleteUserRequest request = userMapper.toDeleteUserRequest(userId);
      final DeleteUserResponse resp = stub().deleteUser(request);
      log.debug("User deleted successfully via gRPC: {}", userId);
      return resp.getSuccess();
    } catch (StatusRuntimeException e) {
      log.error("gRPC error deleting user: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public List<UserDto> list(final Integer page, final Integer pageSize, final String role) {
    try {
      log.debug("Listing users via gRPC: page={}, pageSize={}, role={}", page, pageSize, role);
      final ListUsersRequest request = userMapper.toListUsersRequest(page, pageSize, role);
      return userMapper.toUserViewList(stub().listUsers(request).getUsersList());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error listing users: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public LoginResultDto login(final String email, final String password) {
    try {
      log.debug("User login via gRPC: {}", email);
      final LoginRequest request = userMapper.toLoginRequest(email, password);
      final LoginResponse resp = stub().login(request);
      log.debug("User login successful via gRPC: {}", email);
      return new LoginResultDto(resp.getAccessToken(), resp.getUserId());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error during login: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public AddressDto addAddressToUser(final String userId, final AddressDto address) {
    try {
      log.debug("Adding address to user via gRPC: userId={}", userId);
      final AddAddressToUserRequest request = userMapper.toAddAddressToUserRequest(userId, address);
      final AddAddressToUserResponse resp = stub().addAddressToUser(request);
      log.debug("Address added successfully via gRPC for user: {}", userId);
      return userMapper.toAddressView(resp.getAddress());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error adding address to user: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public List<AddressDto> listAddressesByUser(final String userId) {
    try {
      log.debug("Listing addresses for user via gRPC: userId={}", userId);
      final ListAddressesByUserRequest request = userMapper.toListAddressesByUserRequest(userId);
      final ListAddressesByUserResponse resp = stub().listAddressesByUser(request);
      log.debug("Addresses listed successfully via gRPC for user: {}", userId);
      return userMapper.toAddressViewList(resp.getAddressesList());
    } catch (StatusRuntimeException e) {
      log.error("gRPC error listing addresses for user: {}", e.getMessage());
      throw GrpcErrorMapper.toHttp(e);
    }
  }
}
