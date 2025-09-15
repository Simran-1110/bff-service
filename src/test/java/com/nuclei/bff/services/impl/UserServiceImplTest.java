package com.nuclei.bff.services.impl;

import com.nuclei.bff.dto.*;
import com.nuclei.bff.services.ICacheService;
import com.nuclei.bff.services.IUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private IUserService userService;

    @Mock
    private ICacheService cacheService;

    private UserServiceImpl userServiceImpl;

    @BeforeEach
    void setUp() {
        userServiceImpl = new UserServiceImpl(userService, cacheService);
    }

    @Test
    void testCreate_WithValidUser_ShouldCreateAndCache() {
        // Given
        final UserDto inputUser = createTestUser("user-123", "test@example.com");
        final UserDto createdUser = createTestUser("user-123", "test@example.com");
        
        when(userService.create(inputUser)).thenReturn(createdUser);

        // When
        final UserDto result = userServiceImpl.create(inputUser);

        // Then
        assertNotNull(result);
        assertEquals(createdUser, result);
        verify(userService).create(inputUser);
        verify(cacheService).setUser("user-123", createdUser);
        verify(cacheService).invalidateUserLists();
    }

    @Test
    void testCreate_WithNullUserId_ShouldNotCache() {
        // Given
        final UserDto inputUser = createTestUser(null, "test@example.com");
        final UserDto createdUser = createTestUser(null, "test@example.com");
        
        when(userService.create(inputUser)).thenReturn(createdUser);

        // When
        final UserDto result = userServiceImpl.create(inputUser);

        // Then
        assertNotNull(result);
        verify(userService).create(inputUser);
        verify(cacheService, never()).setUser(anyString(), any(UserDto.class));
        verify(cacheService, never()).invalidateUserLists();
    }

    @Test
    void testGetById_WithCacheHit_ShouldReturnCachedUser() {
        // Given
        final String userId = "user-123";
        final UserDto cachedUser = createTestUser(userId, "cached@example.com");
        
        when(cacheService.getUser(userId)).thenReturn(cachedUser);

        // When
        final UserDto result = userServiceImpl.getById(userId);

        // Then
        assertNotNull(result);
        assertEquals(cachedUser, result);
        verify(cacheService).getUser(userId);
        verifyNoInteractions(userService);
    }

    @Test
    void testGetById_WithCacheMiss_ShouldFetchFromService() {
        // Given
        final String userId = "user-123";
        final UserDto serviceUser = createTestUser(userId, "service@example.com");
        
        when(cacheService.getUser(userId)).thenReturn(null);
        when(userService.getById(userId)).thenReturn(serviceUser);

        // When
        final UserDto result = userServiceImpl.getById(userId);

        // Then
        assertNotNull(result);
        assertEquals(serviceUser, result);
        verify(cacheService).getUser(userId);
        verify(userService).getById(userId);
        verify(cacheService).setUser(userId, serviceUser);
    }

    @Test
    void testGetById_WithNullResult_ShouldNotCache() {
        // Given
        final String userId = "user-123";
        
        when(cacheService.getUser(userId)).thenReturn(null);
        when(userService.getById(userId)).thenReturn(null);

        // When
        final UserDto result = userServiceImpl.getById(userId);

        // Then
        assertNull(result);
        verify(cacheService).getUser(userId);
        verify(userService).getById(userId);
        verify(cacheService, never()).setUser(anyString(), any(UserDto.class));
    }

    @Test
    void testGetByEmail_ShouldFetchFromServiceAndCache() {
        // Given
        final String email = "test@example.com";
        final UserDto serviceUser = createTestUser("user-123", email);
        
        when(userService.getByEmail(email)).thenReturn(serviceUser);

        // When
        final UserDto result = userServiceImpl.getByEmail(email);

        // Then
        assertNotNull(result);
        assertEquals(serviceUser, result);
        verify(userService).getByEmail(email);
        verify(cacheService).setUser("user-123", serviceUser);
    }

    @Test
    void testGetByEmail_WithNullUserId_ShouldNotCache() {
        // Given
        final String email = "test@example.com";
        final UserDto serviceUser = createTestUser(null, email);
        
        when(userService.getByEmail(email)).thenReturn(serviceUser);

        // When
        final UserDto result = userServiceImpl.getByEmail(email);

        // Then
        assertNotNull(result);
        verify(userService).getByEmail(email);
        verify(cacheService, never()).setUser(anyString(), any(UserDto.class));
    }

    @Test
    void testUpdate_ShouldUpdateAndCache() {
        // Given
        final String userId = "user-123";
        final UserDto inputUser = createTestUser(userId, "updated@example.com");
        final UserDto updatedUser = createTestUser(userId, "updated@example.com");
        
        when(userService.update(userId, inputUser)).thenReturn(updatedUser);

        // When
        final UserDto result = userServiceImpl.update(userId, inputUser);

        // Then
        assertNotNull(result);
        assertEquals(updatedUser, result);
        verify(userService).update(userId, inputUser);
        verify(cacheService).setUser(userId, updatedUser);
        verify(cacheService).invalidateUserLists();
    }

    @Test
    void testDelete_WithSuccess_ShouldInvalidateCache() {
        // Given
        final String userId = "user-123";
        
        when(userService.delete(userId)).thenReturn(true);

        // When
        final boolean result = userServiceImpl.delete(userId);

        // Then
        assertTrue(result);
        verify(userService).delete(userId);
        verify(cacheService).invalidateUser(userId);
    }

    @Test
    void testDelete_WithFailure_ShouldNotInvalidateCache() {
        // Given
        final String userId = "user-123";
        
        when(userService.delete(userId)).thenReturn(false);

        // When
        final boolean result = userServiceImpl.delete(userId);

        // Then
        assertFalse(result);
        verify(userService).delete(userId);
        verify(cacheService, never()).invalidateUser(anyString());
    }

    @Test
    void testList_WithCacheHit_ShouldReturnCachedList() {
        // Given
        final Integer page = 1;
        final Integer size = 10;
        final String role = "USER";
        final List<UserDto> cachedUsers = Arrays.asList(
            createTestUser("user-1", "user1@example.com"),
            createTestUser("user-2", "user2@example.com")
        );
        
        when(cacheService.getUserList(anyString())).thenReturn(cachedUsers);

        // When
        final List<UserDto> result = userServiceImpl.list(page, size, role);

        // Then
        assertNotNull(result);
        assertEquals(cachedUsers, result);
        verify(cacheService).getUserList(anyString());
        verifyNoInteractions(userService);
    }

    @Test
    void testList_WithCacheMiss_ShouldFetchFromService() {
        // Given
        final Integer page = 1;
        final Integer size = 10;
        final String role = "USER";
        final List<UserDto> serviceUsers = Arrays.asList(
            createTestUser("user-1", "user1@example.com"),
            createTestUser("user-2", "user2@example.com")
        );
        
        when(cacheService.getUserList(anyString())).thenReturn(null);
        when(userService.list(page, size, role)).thenReturn(serviceUsers);

        // When
        final List<UserDto> result = userServiceImpl.list(page, size, role);

        // Then
        assertNotNull(result);
        assertEquals(serviceUsers, result);
        verify(cacheService).getUserList(anyString());
        verify(userService).list(page, size, role);
        verify(cacheService).setUserList(anyString(), eq(serviceUsers));
    }

    @Test
    void testList_WithEmptyResult_ShouldNotCache() {
        // Given
        final Integer page = 1;
        final Integer size = 10;
        final String role = "USER";
        final List<UserDto> emptyUsers = Collections.emptyList();
        
        when(cacheService.getUserList(anyString())).thenReturn(null);
        when(userService.list(page, size, role)).thenReturn(emptyUsers);

        // When
        final List<UserDto> result = userServiceImpl.list(page, size, role);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(cacheService).getUserList(anyString());
        verify(userService).list(page, size, role);
        verify(cacheService, never()).setUserList(anyString(), anyList());
    }

    @Test
    void testList_WithNullParameters_ShouldUseDefaults() {
        // Given
        final List<UserDto> serviceUsers = Arrays.asList(createTestUser("user-1", "user1@example.com"));
        
        lenient().when(cacheService.getUserList(anyString())).thenReturn(null);
        lenient().when(userService.list(null, null, null)).thenReturn(serviceUsers);

        // When
        final List<UserDto> result = userServiceImpl.list(null, null, null);

        // Then
        assertNotNull(result);
        verify(userService).list(null, null, null);
    }

    @Test
    void testLogin_ShouldNotCache() {
        // Given
        final String email = "test@example.com";
        final String password = "password123";
        final LoginResultDto loginResult = new LoginResultDto("jwt-token", "user-123");
        
        when(userService.login(email, password)).thenReturn(loginResult);

        // When
        final LoginResultDto result = userServiceImpl.login(email, password);

        // Then
        assertNotNull(result);
        assertEquals(loginResult, result);
        verify(userService).login(email, password);
        verifyNoInteractions(cacheService);
    }

    @Test
    void testAddAddressToUser_WithSuccess_ShouldInvalidateCache() {
        // Given
        final String userId = "user-123";
        final AddressDto address = createTestAddress("address-1");
        final AddressDto addedAddress = createTestAddress("address-1");
        
        when(userService.addAddressToUser(userId, address)).thenReturn(addedAddress);

        // When
        final AddressDto result = userServiceImpl.addAddressToUser(userId, address);

        // Then
        assertNotNull(result);
        assertEquals(addedAddress, result);
        verify(userService).addAddressToUser(userId, address);
        verify(cacheService).invalidateUser(userId);
    }

    @Test
    void testAddAddressToUser_WithNullResult_ShouldNotInvalidateCache() {
        // Given
        final String userId = "user-123";
        final AddressDto address = createTestAddress("address-1");
        
        when(userService.addAddressToUser(userId, address)).thenReturn(null);

        // When
        final AddressDto result = userServiceImpl.addAddressToUser(userId, address);

        // Then
        assertNull(result);
        verify(userService).addAddressToUser(userId, address);
        verify(cacheService, never()).invalidateUser(anyString());
    }

    @Test
    void testListAddressesByUser_ShouldNotCache() {
        // Given
        final String userId = "user-123";
        final List<AddressDto> addresses = Arrays.asList(
            createTestAddress("address-1"),
            createTestAddress("address-2")
        );
        
        when(userService.listAddressesByUser(userId)).thenReturn(addresses);

        // When
        final List<AddressDto> result = userServiceImpl.listAddressesByUser(userId);

        // Then
        assertNotNull(result);
        assertEquals(addresses, result);
        verify(userService).listAddressesByUser(userId);
        verifyNoInteractions(cacheService);
    }

    // Helper methods
    private UserDto createTestUser(final String userId, final String email) {
        final UserDto user = new UserDto();
        user.setUserId(userId);
        user.setEmail(email);
        user.setFullName("Test User");
        user.setRole("USER");
        return user;
    }

    private AddressDto createTestAddress(final String addressId) {
        return AddressDto.builder()
                .streetLine1("123 Test Street")
                .city("Test City")
                .state("Test State")
                .postalCode("12345")
                .country("Test Country")
                .build();
    }
}
