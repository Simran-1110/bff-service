package com.nuclei.bff.mappers;

import com.nuclei.bff.dto.AddressDto;
import com.nuclei.bff.dto.UserDto;
import com.nuclei.user.v1.messages.AddAddressToUserRequest;
import com.nuclei.user.v1.messages.Address;
import com.nuclei.user.v1.messages.CreateUserRequest;
import com.nuclei.user.v1.messages.DeleteUserRequest;
import com.nuclei.user.v1.messages.Gender;
import com.nuclei.user.v1.messages.GetUserByIdRequest;
import com.nuclei.user.v1.messages.ListAddressesByUserRequest;
import com.nuclei.user.v1.messages.ListUsersRequest;
import com.nuclei.user.v1.messages.LoginRequest;
import com.nuclei.user.v1.messages.UpdateUserRequest;
import com.nuclei.user.v1.messages.User;
import com.nuclei.user.v1.messages.UserRole;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserMapper {

    /**
     * Maps User gRPC message to UserDto DTO
     * @param user The gRPC User message
     * @return UserDto DTO object
     */
    public UserDto toUserView(final User user) {
        final UserDto view = new UserDto();
        view.setUserId(user.getUserId());
        view.setFullName(user.getFullName());
        view.setEmail(user.getEmail());
        view.setPhone(user.getPhone());
        view.setGender(user.getGender().name());
        view.setRole(user.getRole().name());
        return view;
    }

    /**
     * Maps a list of User gRPC messages to a list of UserDto DTOs
     * @param users The list of gRPC User messages
     * @return List of UserDto DTO objects
     */
    public List<UserDto> toUserViewList(final List<User> users) {
        return users.stream()
                .map(this::toUserView)
                .collect(Collectors.toList());
    }

    /**
     * Builds CreateUserRequest from UserDto DTO
     * @param user The UserDto DTO
     * @return CreateUserRequest object
     */
    public CreateUserRequest toCreateUserRequest(final UserDto user) {
        final CreateUserRequest.Builder builder = CreateUserRequest.newBuilder()
                .setFullName(user.getFullName())
                .setEmail(user.getEmail())
                .setPhone(user.getPhone())
                .setGender(Gender.valueOf(user.getGender()))
                .setRole(UserRole.valueOf(user.getRole()));
        
        if (user.getPassword() != null) {
            builder.setPassword(user.getPassword());
        }
        
        return builder.build();
    }

    /**
     * Builds GetUserByIdRequest from user ID
     * @param userId The user ID
     * @return GetUserByIdRequest object
     */
    public GetUserByIdRequest toGetUserByIdRequest(final String userId) {
        return GetUserByIdRequest.newBuilder()
                .setUserId(userId)
                .build();
    }

    /**
     * Builds UpdateUserRequest from user ID and UserDto DTO
     * @param userId The user ID
     * @param user The UserDto DTO with updated fields
     * @return UpdateUserRequest object
     */
    public UpdateUserRequest toUpdateUserRequest(final String userId,
                                                 final UserDto user) {
        final UpdateUserRequest.Builder builder = UpdateUserRequest.newBuilder()
                .setUserId(userId);
        
        if (user.getFullName() != null) {
            builder.setFullName(user.getFullName());
        }
        if (user.getPassword() != null) {
            builder.setPassword(user.getPassword());
        }
        if (user.getEmail() != null) {
            builder.setEmail(user.getEmail());
        }
        if (user.getPhone() != null) {
            builder.setPhone(user.getPhone());
        }
        if (user.getGender() != null) {
            builder.setGender(Gender.valueOf(user.getGender()));
        }
        if (user.getRole() != null) {
            builder.setRole(UserRole.valueOf(user.getRole()));
        }
        
        return builder.build();
    }

    /**
     * Builds DeleteUserRequest from user ID
     * @param userId The user ID
     * @return DeleteUserRequest object
     */
    public DeleteUserRequest toDeleteUserRequest(final String userId) {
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
    public ListUsersRequest toListUsersRequest(final Integer page,
                                               final Integer pageSize,
                                               final String role) {
        final ListUsersRequest.Builder builder = ListUsersRequest.newBuilder();
        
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
     * Builds LoginRequestDto from email and password
     * @param email The user email
     * @param password The user password
     * @return LoginRequestDto object
     */
    public LoginRequest toLoginRequest(final String email,
                                       final String password) {
        return LoginRequest.newBuilder()
                .setEmail(email)
                .setPassword(password)
                .build();
    }

    /**
     * Maps Address gRPC message to AddressDto DTO
     * @param address The gRPC Address message
     * @return AddressDto DTO object
     */
    public AddressDto toAddressView(final Address address) {
        return AddressDto.builder()
                .streetLine1(address.getStreetLine1())
                .streetLine2(address.hasStreetLine2() ? address.getStreetLine2() : "")
                .city(address.getCity())
                .state(address.getState())
                .postalCode(address.getPostalCode())
                .country(address.getCountry())
                .build();
    }

    /**
     * Maps a list of Address gRPC messages to a list of AddressDto DTOs
     * @param addresses The list of gRPC Address messages
     * @return List of AddressDto DTO objects
     */
    public List<AddressDto> toAddressViewList(final List<Address> addresses) {
        return addresses.stream()
                .map(this::toAddressView)
                .collect(Collectors.toList());
    }

    /**
     * Builds Address from AddressDto DTO
     * @param address The AddressDto DTO
     * @return Address object
     */
    public Address toAddress(final AddressDto address) {
        final Address.Builder builder = Address.newBuilder()
                .setStreetLine1(address.getStreetLine1())
                .setCity(address.getCity())
                .setState(address.getState())
                .setPostalCode(address.getPostalCode())
                .setCountry(address.getCountry());
        
        if (address.getStreetLine2() != null) {
            builder.setStreetLine2(address.getStreetLine2());
        }
        
        return builder.build();
    }

    /**
     * Builds AddAddressToUserRequest from user ID and AddressDto DTO
     * @param userId The user ID
     * @param address The AddressDto DTO
     * @return AddAddressToUserRequest object
     */
    public AddAddressToUserRequest toAddAddressToUserRequest(final String userId,
                                                             final AddressDto address) {
        return AddAddressToUserRequest.newBuilder()
                .setUserId(userId)
                .setAddress(toAddress(address))
                .build();
    }

    /**
     * Builds ListAddressesByUserRequest from user ID
     * @param userId The user ID
     * @return ListAddressesByUserRequest object
     */
    public ListAddressesByUserRequest toListAddressesByUserRequest(final String userId) {
        return ListAddressesByUserRequest.newBuilder()
                .setUserId(userId)
                .build();
    }
}
