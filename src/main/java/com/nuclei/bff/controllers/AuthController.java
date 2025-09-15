package com.nuclei.bff.controllers;

import com.nuclei.bff.dto.LoginRequestDto;
import com.nuclei.bff.dto.LoginResponseDto;
import com.nuclei.bff.dto.UserDto;
import com.nuclei.bff.services.impl.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import com.nuclei.bff.dto.LoginResultDto;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Validated
@Slf4j
public class AuthController {

    private final UserServiceImpl userService;

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody UserDto request) {
        log.info("User registration request for email: {}", request.getEmail());
        UserDto user = userService.create(request);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        log.info("User login request for email: {}", request.getEmail());
        
        try {
            // Direct call to user service for login - returns both token and userId
            LoginResultDto loginResult = userService.login(request.getEmail(), request.getPassword());
            
            log.info("User login successful for email: {}", request.getEmail());
            return ResponseEntity.ok(new LoginResponseDto(loginResult.getAccessToken(), loginResult.getUserId(), "Bearer"));
            
        } catch (Exception e) {
            log.error("Login failed for email: {}", request.getEmail(), e);
            throw e; // Let the error handler deal with it
        }
    }
}
