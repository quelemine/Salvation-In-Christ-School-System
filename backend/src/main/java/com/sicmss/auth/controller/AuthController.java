package com.sicmss.auth.controller;

import com.sicmss.auth.dto.LoginRequestDto;
import com.sicmss.auth.dto.LoginResponseDto;
import com.sicmss.auth.dto.RegisterRequestDto;
import com.sicmss.auth.dto.ChangePasswordRequestDto;
import com.sicmss.auth.service.AuthenticationService;
import com.sicmss.common.dto.ApiResponse;
import com.sicmss.users.dto.UserResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for authentication operations.
 * Provides endpoints for login, registration, token refresh, and password change.
 */
@Tag(name = "Authentication", description = "Authentication endpoints")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Register a new user.
     */
    @Operation(summary = "Register a new user", description = "Register a new user with the provided details")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponseDto>> register(@Valid @RequestBody RegisterRequestDto registerRequestDto) {
        UserResponseDto user = authenticationService.register(registerRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", user));
    }

    /**
     * Login user.
     */
    @Operation(summary = "Login user", description = "Authenticate user and return access and refresh tokens")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDto>> login(@Valid @RequestBody LoginRequestDto loginRequestDto) {
        LoginResponseDto loginResponse = authenticationService.login(loginRequestDto);
        return ResponseEntity.ok(ApiResponse.success("Login successful", loginResponse));
    }

    /**
     * Refresh access token.
     */
    @Operation(summary = "Refresh access token", description = "Refresh access token using refresh token")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<String>> refreshToken(@RequestHeader("Authorization") String refreshToken) {
        // Extract token from "Bearer <token>" format
        String token = refreshToken.replace("Bearer ", "");
        String newAccessToken = authenticationService.refreshToken(token);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", newAccessToken));
    }

    /**
     * Change password for authenticated user.
     */
    @Operation(summary = "Change password", description = "Change password for the authenticated user")
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequestDto changePasswordRequestDto,
            @AuthenticationPrincipal UserDetails userDetails) {
        authenticationService.changePassword(userDetails.getUsername(), changePasswordRequestDto);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
    }
}
