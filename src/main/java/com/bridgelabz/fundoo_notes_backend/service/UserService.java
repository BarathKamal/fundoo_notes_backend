package com.bridgelabz.fundoo_notes_backend.service;

import com.bridgelabz.fundoo_notes_backend.dto.request.LoginRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.UserRegisterRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.LoginResponseDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.UserResponseDto;

/**
 * Defines user registration and login operations for the application.
 * Authentication integrations remain separate from the existing UC5 service flow.
 */

// UC17: Token and OTP Caching
// UC5: Implement UserService and UserController
public interface UserService {

    // Registers a new user and returns non-sensitive user details.
    UserResponseDto register(UserRegisterRequestDto requestDto);

    // Blacklists the supplied bearer token during logout.
    void logout(String authorizationHeader);

    // Finds a user by email and prepares the UC6 authentication integration response.
    LoginResponseDto login(LoginRequestDto requestDto);
}
