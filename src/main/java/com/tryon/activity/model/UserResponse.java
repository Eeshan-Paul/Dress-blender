package com.tryon.activity.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Activity-layer response model for a user profile.
 * Passed to Thymeleaf templates; never exposes sensitive fields like
 * passwordHash.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String email;
    private String name;
    private String profilePicture;
    private String profileDriveId;
    private String driveFolderId;
    private boolean enabled;
}
