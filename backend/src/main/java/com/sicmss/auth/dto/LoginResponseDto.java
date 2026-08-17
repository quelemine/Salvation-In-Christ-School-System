package com.sicmss.auth.dto;

import com.sicmss.users.dto.UserResponseDto;

/**
 * DTO for login response containing tokens and user info.
 */
public class LoginResponseDto {

    private String accessToken;
    private String refreshToken;
    private UserResponseDto user;

    // Getters and Setters
    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }

    public UserResponseDto getUser() { return user; }
    public void setUser(UserResponseDto user) { this.user = user; }
}
