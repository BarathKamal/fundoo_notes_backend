package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.dto.request.LoginRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.UserRegisterRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.LoginResponseDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.UserResponseDto;
import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.exception.InvalidCredentialsException;
import com.bridgelabz.fundoo_notes_backend.exception.UserAlreadyExistsException;
import com.bridgelabz.fundoo_notes_backend.exception.UserNotFoundException;
import com.bridgelabz.fundoo_notes_backend.messaging.UserRegistrationEvent;
import com.bridgelabz.fundoo_notes_backend.messaging.UserRegistrationProducer;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import com.bridgelabz.fundoo_notes_backend.service.TokenAndOtpCacheService;
import com.bridgelabz.fundoo_notes_backend.service.UserService;
import com.bridgelabz.fundoo_notes_backend.util.TokenUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Implements user registration and login service operations using UserRepository.
 * Uses BCrypt password verification and signed JWT generation for successful logins.
 */

// UC17: Token and OTP Caching
// UC13: Implement JMS-Based Asynchronous Messaging
// UC11: Add Logging Statements at Important Service Points
// UC7: Add Global Exception Classes and Handler
@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenUtil tokenUtil;
    private final UserRegistrationProducer registrationProducer;
    private final TokenAndOtpCacheService tokenAndOtpCacheService;

    // Injects repository, password encoding, and JWT utility dependencies.
    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           TokenUtil tokenUtil,
                           UserRegistrationProducer registrationProducer,
                           TokenAndOtpCacheService tokenAndOtpCacheService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenUtil = tokenUtil;
        this.registrationProducer = registrationProducer;
        this.tokenAndOtpCacheService = tokenAndOtpCacheService;
    }

    // Registers a new user after checking for an existing email address.
    @Override
    public UserResponseDto register(UserRegisterRequestDto requestDto) {
        if (userRepository.findByEmail(requestDto.getEmail()).isPresent()) {
            log.warn("Registration rejected because email is already registered");
            throw new UserAlreadyExistsException("Email is already registered");
        }

        User user = new User();
        user.setFirstName(requestDto.getFirstName());
        user.setEmail(requestDto.getEmail());
        user.setPassword(passwordEncoder.encode(requestDto.getPassword()));

        log.debug("Encoding password and saving registration for user ID lookup");
        User savedUser = userRepository.save(user);
        registrationProducer.publishRegistration(new UserRegistrationEvent(savedUser.getEmail()));
        log.info("User registered successfully with user ID {}", savedUser.getId());
        return new UserResponseDto(savedUser.getId(), savedUser.getFirstName(), savedUser.getEmail());
    }

    // Invalidates the supplied bearer token by adding it to the Redis blacklist.
    @Override
    public void logout(String authorizationHeader) {
        tokenUtil.blacklistToken(authorizationHeader);
        log.info("Bearer token invalidated successfully");
    }

    // Verifies credentials and generates a JWT after a successful login.
    @Override
    public LoginResponseDto login(LoginRequestDto requestDto) {
        User user = userRepository.findByEmail(requestDto.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login rejected because no matching user was found");
                    return new UserNotFoundException("User not found");
                });

        if (!passwordEncoder.matches(requestDto.getPassword(), user.getPassword())) {
            log.warn("Login rejected due to invalid credentials for user ID {}", user.getId());
            throw new InvalidCredentialsException("Invalid credentials");
        }

        log.debug("Password matched successfully for user ID {}", user.getId());
        String token = tokenUtil.generateToken(user.getId());
        long remainingValidityMillis = tokenUtil.getRemainingValidityMillis("Bearer " + token);
        tokenAndOtpCacheService.storeTokenMetadata(
                token,
                user.getId(),
                java.time.Duration.ofMillis(remainingValidityMillis)
        );
        log.info("Login successful for user ID {}", user.getId());
        return new LoginResponseDto(token, "Login successful");
    }
}
