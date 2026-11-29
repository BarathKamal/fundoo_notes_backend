package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.dto.request.LoginRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.UserRegisterRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.LoginResponseDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.UserResponseDto;
import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import com.bridgelabz.fundoo_notes_backend.service.UserService;
import org.springframework.stereotype.Service;

/**
 * Implements user registration and login service operations using UserRepository.
 * Password verification and JWT generation are explicitly deferred to UC6.
 */

// UC5: Implement UserService and UserController
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    // Injects the repository required for user persistence and lookup.
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Registers a new user after checking for an existing email address.
    @Override
    public UserResponseDto register(UserRegisterRequestDto requestDto) {
        if (userRepository.findByEmail(requestDto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setFirstName(requestDto.getFirstName());
        user.setEmail(requestDto.getEmail());
        user.setPassword(requestDto.getPassword());

        User savedUser = userRepository.save(user);
        return new UserResponseDto(savedUser.getId(), savedUser.getFirstName(), savedUser.getEmail());
    }

    // Locates a user and marks password verification and JWT generation for UC6.
    @Override
    public LoginResponseDto login(LoginRequestDto requestDto) {
        User user = userRepository.findByEmail(requestDto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // UC6: Verify requestDto.getPassword() against user.getPassword().
        // UC6: Generate and return a real JWT token instead of a null token.
        return new LoginResponseDto(null, "Login user lookup completed; authentication pending UC6 integration");
    }
}
