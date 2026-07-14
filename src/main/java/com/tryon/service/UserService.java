package com.tryon.service;

import com.tryon.dto.RegisterRequest;
import com.tryon.entity.AppUser;
import com.tryon.entity.VerificationToken;
import com.tryon.repository.UserRepository;
import com.tryon.repository.VerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${app.base-url}")
    private String baseUrl;

    public void registerUser(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        AppUser user = AppUser.builder()
                .email(req.getEmail())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .name(req.getFullName())
                .enabled(false) // Require email verification
                .build();
        
        userRepository.save(user);

        VerificationToken token = new VerificationToken(user);
        tokenRepository.save(token);

        String verificationUrl = baseUrl + "/auth/verify?token=" + token.getToken();
        emailService.sendVerificationEmail(user, verificationUrl);
    }

    public String verifyEmail(String tokenStr) {
        VerificationToken token = tokenRepository.findByToken(tokenStr)
                .orElseThrow(() -> new IllegalArgumentException("Invalid verification token"));

        if (token.isExpired()) {
            tokenRepository.delete(token);
            return "Token has expired. Please register again.";
        }

        AppUser user = token.getUser();
        user.setEnabled(true);
        userRepository.save(user);

        tokenRepository.delete(token);
        return "Email verified successfully! You can now log in.";
    }

    public AppUser findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }
    
    public void updateDriveFolderId(Long userId, String folderId) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setDriveFolderId(folderId);
            userRepository.save(user);
        });
    }
}
