package com.sicmss.users.mapper;

import com.sicmss.users.dto.UserCreateDto;
import com.sicmss.users.dto.UserResponseDto;
import com.sicmss.users.dto.UserUpdateDto;
import com.sicmss.users.entity.User;
import org.springframework.stereotype.Component;

/**
 * Mapper for User entity and DTOs.
 */
@Component
public class UserMapper {

    /**
     * Convert UserCreateDto to User entity.
     */
    public User toEntity(UserCreateDto dto) {
        if (dto == null) {
            return null;
        }

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setUsername(dto.getUsername());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setProfileImage(dto.getProfileImage());
        user.setRole(dto.getRole());
        return user;
    }

    /**
     * Convert User entity to UserResponseDto.
     */
    public UserResponseDto toResponseDto(User entity) {
        if (entity == null) {
            return null;
        }

        UserResponseDto dto = new UserResponseDto();
        dto.setId(entity.getId());
        dto.setEmail(entity.getEmail());
        dto.setUsername(entity.getUsername());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setPhoneNumber(entity.getPhoneNumber());
        dto.setProfileImage(entity.getProfileImage());
        dto.setRole(entity.getRole());
        dto.setStatus(entity.getStatus());
        dto.setEmailVerified(entity.getEmailVerified());
        dto.setLastLoginAt(entity.getLastLoginAt());
        dto.setPasswordChangedAt(entity.getPasswordChangedAt());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    /**
     * Convert User entity to UserUpdateDto.
     */
    public UserUpdateDto toUpdateDto(User entity) {
        if (entity == null) {
            return null;
        }

        UserUpdateDto dto = new UserUpdateDto();
        dto.setEmail(entity.getEmail());
        dto.setUsername(entity.getUsername());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setPhoneNumber(entity.getPhoneNumber());
        dto.setProfileImage(entity.getProfileImage());
        dto.setRole(entity.getRole());
        dto.setStatus(entity.getStatus());
        return dto;
    }

    /**
     * Update User entity from UserUpdateDto.
     */
    public void updateEntityFromDto(UserUpdateDto dto, User entity) {
        if (dto == null || entity == null) {
            return;
        }

        if (dto.getEmail() != null) {
            entity.setEmail(dto.getEmail());
        }
        if (dto.getUsername() != null) {
            entity.setUsername(dto.getUsername());
        }
        if (dto.getFirstName() != null) {
            entity.setFirstName(dto.getFirstName());
        }
        if (dto.getLastName() != null) {
            entity.setLastName(dto.getLastName());
        }
        if (dto.getPhoneNumber() != null) {
            entity.setPhoneNumber(dto.getPhoneNumber());
        }
        if (dto.getProfileImage() != null) {
            entity.setProfileImage(dto.getProfileImage());
        }
        if (dto.getRole() != null) {
            entity.setRole(dto.getRole());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
    }
}
