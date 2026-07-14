package com.tryon.security;

import com.tryon.entity.AppUser;
import com.tryon.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CustomOidcUserService extends OidcUserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        processUser(oidcUser);
        return oidcUser;
    }

    private void processUser(OidcUser oidcUser) {
        String googleId = oidcUser.getSubject();
        String email = oidcUser.getEmail();
        String name = oidcUser.getFullName();
        String picture = oidcUser.getPicture();

        userRepository.findByGoogleId(googleId).orElseGet(() -> {
            AppUser existingEmailUser = userRepository.findByEmail(email).orElse(null);
            if (existingEmailUser != null) {
                // Link Google account to existing email account
                existingEmailUser.setGoogleId(googleId);
                existingEmailUser.setProfilePicture(picture);
                if (!existingEmailUser.isEnabled()) {
                    existingEmailUser.setEnabled(true);
                }
                return userRepository.save(existingEmailUser);
            }

            AppUser newUser = AppUser.builder()
                .googleId(googleId)
                .email(email)
                .name(name)
                .profilePicture(picture)
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .build();
            return userRepository.save(newUser);
        });
    }
}
