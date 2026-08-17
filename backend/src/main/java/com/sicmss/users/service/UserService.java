package com.sicmss.users.service;

import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ConflictException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.users.dto.UserCreateDto;
import com.sicmss.users.dto.UserResponseDto;
import com.sicmss.users.dto.UserUpdateDto;
import com.sicmss.users.entity.User;
import com.sicmss.users.entity.UserRole;
import com.sicmss.users.entity.UserStatus;
import com.sicmss.users.mapper.UserMapper;
import com.sicmss.users.repository.UserRepository;
import com.sicmss.util.PasswordGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service class for User business logic.
 * Handles user CRUD operations and business rules.
 */
@Service
@Transactional
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    /**
     * Create a new user with auto-generated password.
     */
    public UserResponseDto createUser(UserCreateDto userCreateDto) {
        log.info("Creating user with email: {}", userCreateDto.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(userCreateDto.getEmail())) {
            throw new ConflictException("Email already registered: " + userCreateDto.getEmail());
        }

        // Check if username already exists
        if (userCreateDto.getUsername() != null && userRepository.existsByUsername(userCreateDto.getUsername())) {
            throw new ConflictException("Username already taken: " + userCreateDto.getUsername());
        }

        // Generate default password if not provided
        String password = userCreateDto.getPassword();
        if (password == null || password.isEmpty()) {
            password = PasswordGenerator.generateSICMSSPassword();
            log.info("Generated default password for user: {}", userCreateDto.getEmail());
        }

        // Create user entity
        User user = userMapper.toEntity(userCreateDto);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setStatus(UserStatus.ACTIVE);
        user.setPasswordChangeRequired(true); // Require password change on first login

        // Save user
        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getId());

        return userMapper.toResponseDto(savedUser);
    }

    /**
     * Get user by ID.
     */
    @Transactional(readOnly = true)
    public UserResponseDto getUserById(UUID id) {
        log.info("Fetching user with ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return userMapper.toResponseDto(user);
    }

    /**
     * Get user by email.
     */
    @Transactional(readOnly = true)
    public UserResponseDto getUserByEmail(String email) {
        log.info("Fetching user with email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return userMapper.toResponseDto(user);
    }

    /**
     * Get user entity by email (for internal use).
     */
    @Transactional(readOnly = true)
    public User getUserEntityByEmail(String email) {
        log.info("Fetching user entity with email: {}", email);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    /**
     * Get all users with pagination.
     */
    @Transactional(readOnly = true)
    public Page<UserResponseDto> getAllUsers(Pageable pageable) {
        log.info("Fetching all users with pagination");
        Page<User> users = userRepository.findAll(pageable);
        return users.map(userMapper::toResponseDto);
    }

    /**
     * Get users by role.
     */
    @Transactional(readOnly = true)
    public List<UserResponseDto> getUsersByRole(UserRole role) {
        log.info("Fetching users with role: {}", role);
        List<User> users = userRepository.findByRole(role);
        return users.stream()
                .map(userMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Update user.
     */
    public UserResponseDto updateUser(UUID id, UserUpdateDto userUpdateDto) {
        log.info("Updating user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        // Check if email is being changed and if it already exists
        if (userUpdateDto.getEmail() != null && !userUpdateDto.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(userUpdateDto.getEmail())) {
                throw new ConflictException("Email already registered: " + userUpdateDto.getEmail());
            }
        }

        // Check if username is being changed and if it already exists
        if (userUpdateDto.getUsername() != null && !userUpdateDto.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(userUpdateDto.getUsername())) {
                throw new ConflictException("Username already taken: " + userUpdateDto.getUsername());
            }
        }

        // Update user fields
        userMapper.updateEntityFromDto(userUpdateDto, user);

        // Save updated user
        User updatedUser = userRepository.save(user);
        log.info("User updated successfully with ID: {}", updatedUser.getId());

        return userMapper.toResponseDto(updatedUser);
    }

    /**
     * Delete user (soft delete).
     */
    public void deleteUser(UUID id) {
        log.info("Deleting user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        user.setStatus(UserStatus.DELETED);
        user.setDeletedAt(java.time.LocalDateTime.now());
        userRepository.save(user);

        log.info("User deleted successfully with ID: {}", id);
    }

    /**
     * Change user password.
     */
    public void changePassword(UUID id, String currentPassword, String newPassword) {
        log.info("Changing password for user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        // Verify current password
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        // Update password
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setPasswordChangedAt(java.time.LocalDateTime.now());
        userRepository.save(user);

        log.info("Password changed successfully for user with ID: {}", id);
    }

    /**
     * Update user status.
     */
    public void updateUserStatus(UUID id, UserStatus status) {
        log.info("Updating status to {} for user with ID: {}", status, id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        user.setStatus(status);
        userRepository.save(user);

        log.info("User status updated successfully for user with ID: {}", id);
    }

    /**
     * Update profile image for user.
     */
    public UserResponseDto updateProfileImage(UUID id, MultipartFile file) {
        log.info("Updating profile image for user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        try {
            // Create upload directory if it doesn't exist
            String uploadDir = "uploads/profile-images";
            Path uploadPath = Paths.get(uploadDir);
            
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename != null ? 
                originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
            
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Update user profile image path
            user.setProfileImage("/uploads/profile-images/" + uniqueFilename);
            userRepository.save(user);

            log.info("Profile image updated successfully for user with ID: {}", id);
            return userMapper.toResponseDto(user);
        } catch (IOException e) {
            log.error("Failed to upload profile image for user with ID: {}", id, e);
            throw new BadRequestException("Failed to upload profile image: " + e.getMessage());
        }
    }
}
