package com.tryon.component.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Component-layer domain model for an application user.
 *
 * This is the canonical representation of a user within the business layer.
 * It is decoupled from both the HTTP layer (activity.model) and the
 * database layer (datastore.model / jOOQ-generated POJOs).
 *
 * Mapping from/to adjacent layers is handled by MapStruct interfaces
 * declared in the {@code builder} package.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserModel {

    private Long id;
    private String googleId;
    private String email;
    private String name;
    private String passwordHash;
    private String profilePicture;
    private String profileDriveId;
    private String driveFolderId;
    private boolean enabled;
    private LocalDateTime createdAt;
}
