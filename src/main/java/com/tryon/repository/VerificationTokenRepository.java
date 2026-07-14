package com.tryon.repository;

import com.tryon.entity.AppUser;
import com.tryon.entity.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByToken(String token);
    void deleteByUser(AppUser user);
    void deleteByExpiryDateBefore(LocalDateTime now);
}
