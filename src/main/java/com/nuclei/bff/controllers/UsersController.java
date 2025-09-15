package com.nuclei.bff.controllers;

import com.nuclei.bff.dto.UserDto;
import com.nuclei.bff.services.impl.UserServiceImpl;
import com.nuclei.bff.dto.AddressDto;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Validated
public class UsersController {

  private final UserServiceImpl users;

  @PostMapping
  public ResponseEntity<UserDto> create(@Valid @RequestBody UserDto req,
                                        @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    return ResponseEntity.ok(users.create(req));
  }

  @GetMapping("/{userId}")
  public ResponseEntity<UserDto> get(@PathVariable String userId,
                                     @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    return ResponseEntity.ok(users.getById(userId));
  }

  @PatchMapping("/{userId}")
  public ResponseEntity<UserDto> update(@PathVariable String userId,
                                        @RequestBody UserDto req,
                                        @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    return ResponseEntity.ok(users.update(userId, req));
  }

  @DeleteMapping("/{userId}")
  public ResponseEntity<Void> delete(@PathVariable String userId,
                                     @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    users.delete(userId);
    return ResponseEntity.noContent().build();
  }

  @GetMapping
  public ResponseEntity<List<UserDto>> list(@RequestParam(required=false) Integer page,
                                            @RequestParam(required=false,name="page_size") Integer pageSize,
                                            @RequestParam(required=false) String role,
                                            @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    return ResponseEntity.ok(users.list(page, pageSize, role));
  }

  @PostMapping("/{userId}/addresses")
  public ResponseEntity<AddressDto> addAddress(@PathVariable String userId,
                                               @Valid @RequestBody AddressDto address,
                                               @RequestHeader(value = "Authorization", required = true) String authz,
                                               @RequestHeader(value = "user-id", required = true) String requestUserId) {
    addLoggingContext(authz, requestUserId);
    
    // Ensure users can only add addresses to their own profile (unless admin)
    if (!userId.equals(requestUserId)) {
      // TODO: Add admin role check here if needed
      return ResponseEntity.status(403).build();
    }
    
    return ResponseEntity.ok(users.addAddressToUser(userId, address));
  }

  @GetMapping("/{userId}/addresses")
  public ResponseEntity<List<AddressDto>> listAddresses(@PathVariable String userId,
                                                        @RequestHeader(value = "Authorization", required = true) String authz,
                                                        @RequestHeader(value = "user-id", required = true) String requestUserId) {
    addLoggingContext(authz, requestUserId);
    
    // Ensure users can only view their own addresses (unless admin)
    if (!userId.equals(requestUserId)) {
      // TODO: Add admin role check here if needed
      return ResponseEntity.status(403).build();
    }
    
    return ResponseEntity.ok(users.listAddressesByUser(userId));
  }

  private void addLoggingContext(String authz) {
    MDC.put("corrId", UUID.randomUUID().toString());
    if (authz != null) MDC.put("authz", authz);
  }

  private void addLoggingContext(String authz, String userId) {
    MDC.put("corrId", UUID.randomUUID().toString());
    if (authz != null) MDC.put("authz", authz);
    if (userId != null) MDC.put("userId", userId);
  }
}
