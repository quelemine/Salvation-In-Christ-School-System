package com.sicmss.users.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * DTO for profile image upload.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileImageUploadDto {

    @NotNull(message = "Profile image is required")
    private MultipartFile profileImage;
}
