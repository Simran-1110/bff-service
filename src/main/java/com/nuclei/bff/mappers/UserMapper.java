package com.nuclei.bff.mappers;

import com.nuclei.bff.dto.UserView;
import com.nuclei.user.v1.messages.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserMapper {

    /**
     * Maps User gRPC message to UserView DTO
     * @param user The gRPC User message
     * @return UserView DTO object
     */
    public UserView toUserView(User user) {
        UserView view = new UserView();
        view.setUserId(user.getUserId());
        view.setFullName(user.getFullName());
        view.setEmail(user.getEmail());
        view.setPhone(user.getPhone());
        view.setGender(user.getGender().name());
        view.setRole(user.getRole().name());
        return view;
    }

    /**
     * Maps a list of User gRPC messages to a list of UserView DTOs
     * @param users The list of gRPC User messages
     * @return List of UserView DTO objects
     */
    public List<UserView> toUserViewList(List<User> users) {
        return users.stream()
                .map(this::toUserView)
                .collect(Collectors.toList());
    }

    /**
     * Builds CreateUserRequest from UserView DTO
     * @param userView The UserView DTO
     * @return CreateUserRequest object
     */
    public CreateUserRequest toCreateUserRequest(UserView userView) {
        CreateUserRequest.Builder builder = CreateUserRequest.newBuilder()
                .setFullName(userView.getFullName())
                .setEmail(userView.getEmail())
                .setPhone(userView.getPhone())
                .setGender(Gender.valueOf(userView.getGender()))
                .setRole(UserRole.valueOf(userView.getRole()));
        
        if (userView.getPassword() != null) {
            builder.setPassword(userView.getPassword());
        }
        
        return builder.build();
    }

    /**
     * Builds GetUserByIdRequest from user ID
     * @param userId The user ID
     * @return GetUserByIdRequest object
     */
    public GetUserByIdRequest toGetUserByIdRequest(String userId) {
        return GetUserByIdRequest.newBuilder()
                .setUserId(userId)
                .build();
    }

    /**
     * Builds UpdateUserRequest from user ID and UserView DTO
     * @param userId The user ID
     * @param userView The UserView DTO with updated fields
     * @return UpdateUserRequest object
     */
    public UpdateUserRequest toUpdateUserRequest(String userId, UserView userView) {
        UpdateUserRequest.Builder builder = UpdateUserRequest.newBuilder()
                .setUserId(userId);
        
        if (userView.getFullName() != null) {
            builder.setFullName(userView.getFullName());
        }
        if (userView.getPassword() != null) {
            builder.setPassword(userView.getPassword());
        }
        if (userView.getEmail() != null) {
            builder.setEmail(userView.getEmail());
        }
        if (userView.getPhone() != null) {
            builder.setPhone(userView.getPhone());
        }
        if (userView.getGender() != null) {
            builder.setGender(Gender.valueOf(userView.getGender()));
        }
        if (userView.getRole() != null) {
            builder.setRole(UserRole.valueOf(userView.getRole()));
        }
        
        return builder.build();
    }

    /**
     * Builds DeleteUserRequest from user ID
     * @param userId The user ID
     * @return DeleteUserRequest object
     */
    public DeleteUserRequest toDeleteUserRequest(String userId) {
        return DeleteUserRequest.newBuilder()
                .setUserId(userId)
                .build();
    }

    /**
     * Builds ListUsersRequest from pagination and role filter
     * @param page The page number (optional)
     * @param pageSize The page size (optional)
     * @param role The role filter (optional)
     * @return ListUsersRequest object
     */
    public ListUsersRequest toListUsersRequest(Integer page, Integer pageSize, String role) {
        ListUsersRequest.Builder builder = ListUsersRequest.newBuilder();
        
        if (page != null) {
            builder.setPage(page);
        }
        if (pageSize != null) {
            builder.setPageSize(pageSize);
        }
        if (role != null) {
            builder.setRoleFilter(UserRole.valueOf(role));
        }
        
        return builder.build();
    }

    /**
     * Builds LoginRequest from email and password
     * @param email The user email
     * @param password The user password
     * @return LoginRequest object
     */
    public LoginRequest toLoginRequest(String email, String password) {
        return LoginRequest.newBuilder()
                .setEmail(email)
                .setPassword(password)
                .build();
    }
}
