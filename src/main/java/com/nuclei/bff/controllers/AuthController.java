package com.nuclei.bff.controllers;

import com.nuclei.bff.services.UserServiceFacade;
import com.nuclei.bff.dto.LoginRequest;
import com.nuclei.bff.dto.LoginResponse;
import com.nuclei.bff.dto.UserView;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import com.nuclei.bff.dto.LoginResult;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Validated
@Slf4j
public class AuthController {

    private final UserServiceFacade userService;

    @PostMapping("/register")
    public ResponseEntity<UserView> register(@Valid @RequestBody UserView request) {
        log.info("User registration request for email: {}", request.getEmail());
        UserView user = userService.create(request);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("User login request for email: {}", request.getEmail());
        
        try {
            // Direct call to user service for login - returns both token and userId
            LoginResult loginResult = userService.login(request.getEmail(), request.getPassword());
            
            log.info("User login successful for email: {}", request.getEmail());
            return ResponseEntity.ok(new LoginResponse(loginResult.getAccessToken(), loginResult.getUserId(), "Bearer"));
            
        } catch (Exception e) {
            log.error("Login failed for email: {}", request.getEmail(), e);
            throw e; // Let the error handler deal with it
        }
    }
}
