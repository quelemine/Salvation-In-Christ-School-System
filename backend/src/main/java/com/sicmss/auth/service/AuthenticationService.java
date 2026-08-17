package com.sicmss.auth.service;

import com.sicmss.auth.dto.ChangePasswordRequestDto;
import com.sicmss.auth.dto.LoginRequestDto;
import com.sicmss.auth.dto.LoginResponseDto;
import com.sicmss.auth.dto.RegisterRequestDto;
import com.sicmss.common.config.JwtService;
import com.sicmss.common.exception.BadRequestException;
import com.sicmss.users.dto.UserCreateDto;
import com.sicmss.users.dto.UserResponseDto;
import com.sicmss.users.entity.User;
import com.sicmss.users.entity.UserStatus;
import com.sicmss.users.mapper.UserMapper;
import com.sicmss.users.service.CustomUserDetailsService;
import com.sicmss.users.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service for authentication operations.
 * Handles login, registration, and token management.
 */
@Service
public class AuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationService.class);

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationService(AuthenticationManager authenticationManager, UserService userService, 
                              CustomUserDetailsService userDetailsService, JwtService jwtService, 
                              UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Register a new user.
     */
    public UserResponseDto register(RegisterRequestDto registerRequestDto) {
        log.info("Registering new user with email: {}", registerRequestDto.getEmail());

        // Convert to UserCreateDto
        UserCreateDto userCreateDto = new UserCreateDto();
        userCreateDto.setEmail(registerRequestDto.getEmail());
        userCreateDto.setUsername(registerRequestDto.getUsername());
        userCreateDto.setPassword(registerRequestDto.getPassword());
        userCreateDto.setFirstName(registerRequestDto.getFirstName());
        userCreateDto.setLastName(registerRequestDto.getLastName());
        userCreateDto.setPhoneNumber(registerRequestDto.getPhoneNumber());
        userCreateDto.setRole(registerRequestDto.getRole());

        return userService.createUser(userCreateDto);
    }

    /**
     * Authenticate user and generate tokens.
     */
    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        log.info("Authenticating user with email: {}", loginRequestDto.getEmail());

        try {
            // Authenticate user
            log.info("Attempting authentication for: {}", loginRequestDto.getEmail());
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequestDto.getEmail(),
                            loginRequestDto.getPassword()
                    )
            );
            log.info("Authentication successful for: {}", loginRequestDto.getEmail());

            // Load user details
            log.info("Loading user details for: {}", loginRequestDto.getEmail());
            UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequestDto.getEmail());
            log.info("User details loaded successfully");

            // Generate tokens
            String accessToken = jwtService.generateToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);
            log.info("Tokens generated successfully");

            // Get user details
            User user = userService.getUserEntityByEmail(loginRequestDto.getEmail());
            UserResponseDto userResponseDto = userMapper.toResponseDto(user);

            log.info("User authenticated successfully: {}", loginRequestDto.getEmail());

            // Build response
            LoginResponseDto response = new LoginResponseDto();
            response.setAccessToken(accessToken);
            response.setRefreshToken(refreshToken);
            response.setUser(userResponseDto);
            return response;
        } catch (Exception e) {
            log.error("Authentication failed for user: {}. Error: {}", loginRequestDto.getEmail(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Refresh access token.
     */
    public LoginResponseDto refreshToken(LoginRequestDto loginRequestDto) {
        log.info("Refreshing token for user: {}", loginRequestDto.getEmail());

        // Load user details
        UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequestDto.getEmail());

        // Generate new tokens
        String accessToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        // Get user details
        User user = userService.getUserEntityByEmail(loginRequestDto.getEmail());
        UserResponseDto userResponseDto = userMapper.toResponseDto(user);

        log.info("Token refreshed successfully: {}", loginRequestDto.getEmail());

        // Build response
        LoginResponseDto response = new LoginResponseDto();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setUser(userResponseDto);
        return response;
    }

    /**
     * Refresh access token using refresh token.
     */
    public String refreshToken(String refreshToken) {
        log.info("Refreshing access token");

        // Extract username from refresh token
        String username = jwtService.extractUsername(refreshToken);

        // Load user details
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        // Validate refresh token
        if (jwtService.isTokenValid(refreshToken, userDetails)) {
            return jwtService.generateToken(userDetails);
        }

        throw new BadRequestException("Invalid refresh token");
    }

    /**
     * Change password for authenticated user.
     */
    public void changePassword(String username, ChangePasswordRequestDto changePasswordRequestDto) {
        log.info("Changing password for user: {}", username);

        // Validate password confirmation
        if (!changePasswordRequestDto.getNewPassword().equals(changePasswordRequestDto.getConfirmPassword())) {
            throw new BadRequestException("New password and confirmation do not match");
        }

        // Get user
        User user = userService.getUserEntityByEmail(username);

        // Verify current password
        if (!passwordEncoder.matches(changePasswordRequestDto.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        // Update password
        user.setPasswordHash(passwordEncoder.encode(changePasswordRequestDto.getNewPassword()));
        user.setPasswordChangedAt(java.time.LocalDateTime.now());
        user.setPasswordChangeRequired(false); // Clear the requirement flag
        userService.updateUser(user.getId(), userMapper.toUpdateDto(user));

        log.info("Password changed successfully for user: {}", username);
    }
}
