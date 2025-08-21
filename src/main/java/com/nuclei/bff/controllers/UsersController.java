package com.nuclei.bff.controllers;

import com.nuclei.bff.services.UserServiceFacade;
import com.nuclei.bff.dto.UserView;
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

  private final UserServiceFacade users;

  @PostMapping
  public ResponseEntity<UserView> create(@Valid @RequestBody UserView req, @RequestHeader(value = "Authorization", required = false) String authz) {
    decorateMDC(authz);
    return ResponseEntity.ok(users.create(req));
  }

  @GetMapping("/{id}")
  public ResponseEntity<UserView> get(@PathVariable String id, @RequestHeader(value = "Authorization", required = false) String authz) {
    decorateMDC(authz);
    return ResponseEntity.ok(users.getById(id));
  }

  @PatchMapping("/{id}")
  public ResponseEntity<UserView> update(@PathVariable String id, @RequestBody UserView req, @RequestHeader(value = "Authorization", required = false) String authz) {
    decorateMDC(authz);
    return ResponseEntity.ok(users.update(id, req));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable String id, @RequestHeader(value = "Authorization", required = false) String authz) {
    decorateMDC(authz);
    users.delete(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping
  public ResponseEntity<List<UserView>> list(@RequestParam(required=false) Integer page,
                                             @RequestParam(required=false,name="page_size") Integer pageSize,
                                             @RequestParam(required=false) String role,
                                             @RequestHeader(value = "Authorization", required = false) String authz) {
    decorateMDC(authz);
    return ResponseEntity.ok(users.list(page, pageSize, role));
  }

  private void decorateMDC(String authz) {
    MDC.put("corrId", UUID.randomUUID().toString());
    if (authz != null) MDC.put("authz", authz);
  }
}
