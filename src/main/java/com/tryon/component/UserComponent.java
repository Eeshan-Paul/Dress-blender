package com.tryon.component;

import com.tryon.builder.UserBuilder;
import com.tryon.builder.VerificationTokenBuilder;
import com.tryon.component.model.UserModel;
import com.tryon.component.model.VerificationTokenModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Component — UserComponent
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserComponent {

    private final UserBuilder userBuilder;
    private final VerificationTokenBuilder tokenBuilder;
    private final PasswordEncoder passwordEncoder;
    private final EmailComponent emailComponent;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.verification-token-expiry-hours:24}")
    private int tokenExpiryHours;

    public void registerUser(UserModel userModel) {
        if (userBuilder.existsByEmail(userModel.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        userModel.setPasswordHash(passwordEncoder.encode(userModel.getPasswordHash()));
        userModel.setEnabled(false);
        userModel.setCreatedAt(LocalDateTime.now());

        UserModel savedUser = userBuilder.insert(userModel);

        VerificationTokenModel token = tokenBuilder.createToken(savedUser.getId(), tokenExpiryHours);
        String verificationUrl = baseUrl + "/auth/verify?token=" + token.getToken();
        emailComponent.sendVerificationEmail(savedUser, verificationUrl);

        log.info("Registered new user: {}", savedUser.getEmail());
    }

    public String verifyEmail(String tokenStr) {
        VerificationTokenModel token = tokenBuilder.findByToken(tokenStr)
                .orElseThrow(() -> new IllegalArgumentException("Invalid verification token"));

        if (token.isExpired()) {
            tokenBuilder.deleteByToken(tokenStr);
            return "Token has expired. Please register again.";
        }

        userBuilder.enableUser(token.getUserId());
        tokenBuilder.deleteByToken(tokenStr);
        log.info("Email verified for userId={}", token.getUserId());
        return "Email verified successfully! You can now log in.";
    }

    public UserModel resolveGoogleUser(String googleId, String email, String name, String picture) {
        return userBuilder.findByGoogleId(googleId)
                .orElseGet(() -> {
                    UserModel existingByEmail = userBuilder.findByEmail(email).orElse(null);

                    if (existingByEmail != null) {
                        existingByEmail.setGoogleId(googleId);
                        existingByEmail.setProfilePicture(picture);
                        existingByEmail.setEnabled(true);
                        userBuilder.update(existingByEmail);
                        log.info("Linked Google account to existing user: {}", email);
                        return existingByEmail;
                    }

                    UserModel newUser = UserModel.builder()
                            .googleId(googleId)
                            .email(email)
                            .name(name)
                            .profilePicture(picture)
                            .enabled(true)
                            .createdAt(LocalDateTime.now())
                            .build();

                    UserModel saved = userBuilder.insert(newUser);
                    log.info("Created new OAuth2 user: {}", email);
                    return saved;
                });
    }

    @Transactional(readOnly = true)
    public UserModel findByEmail(String email) {
        return userBuilder.findByEmail(email).orElse(null);
    }

    @Transactional(readOnly = true)
    public UserModel findById(Long id) {
        return userBuilder.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }

    public void updateDriveFolderId(Long userId, String folderId) {
        userBuilder.updateDriveFolderId(userId, folderId);
    }

    public void updateProfileDriveId(Long userId, String profileDriveId) {
        userBuilder.updateProfileDriveId(userId, profileDriveId);
    }
}
