package com.tryon.component.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Component-layer domain model for an email verification token.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerificationTokenModel {

    private Long id;
    private String token;
    private Long userId;
    private LocalDateTime expiryDate;
    private LocalDateTime createdAt;

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryDate);
    }
}
