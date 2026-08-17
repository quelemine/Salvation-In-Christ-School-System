package com.sicmss.auth.controller;

import com.sicmss.users.repository.UserRepository;
import com.sicmss.users.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * Temporary utility controller for password reset.
 * Remove this after updating the admin password.
 */
@RestController
@RequestMapping("/util")
public class UtilController {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public UtilController(PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    @GetMapping("/hash/{password}")
    public String generateHash(@PathVariable String password) {
        return passwordEncoder.encode(password);
    }

    @PostMapping("/reset-admin-password")
    public String resetAdminPassword(@RequestParam String newPassword) {
        return userRepository.findByEmail("admin@sicmss.com")
                .map(user -> {
                    user.setPasswordHash(passwordEncoder.encode(newPassword));
                    userRepository.save(user);
                    return "Password updated successfully for admin@sicmss.com";
                })
                .orElse("Admin user not found");
    }
}
