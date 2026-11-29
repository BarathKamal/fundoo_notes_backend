package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.dto.request.LoginRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.UserRegisterRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.LoginResponseDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.UserResponseDto;
import com.bridgelabz.fundoo_notes_backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes REST endpoints for user registration and login operations.
 * Delegates business logic to the UserService implementation.
 */

// UC5: Implement UserService and UserController
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // Injects the service used to process user API requests.
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Registers a user and returns the created user details with HTTP 201.
    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody UserRegisterRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(requestDto));
    }

    // Processes a login request and returns the login response with HTTP 200.
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto requestDto) {
        return ResponseEntity.ok(userService.login(requestDto));
    }
}
