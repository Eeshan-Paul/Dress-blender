package com.tryon.builder;

import com.tryon.builder.mapper.VerificationTokenDatastoreMapper;
import com.tryon.component.model.VerificationTokenModel;
import com.tryon.datastore.VerificationTokenDatastore;
import com.tryon.datastore.model.tables.pojos.VerificationTokens;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Builder — VerificationTokenBuilder
 */
@Component
@RequiredArgsConstructor
public class VerificationTokenBuilder {

    private final VerificationTokenDatastore tokenDatastore;
    private final VerificationTokenDatastoreMapper mapper;

    @Transactional(readOnly = true)
    public Optional<VerificationTokenModel> findByToken(String token) {
        return tokenDatastore.findByToken(token).map(mapper::toModel);
    }

    @Transactional
    public VerificationTokenModel createToken(Long userId, int expiryHours) {
        String token = UUID.randomUUID().toString();
        LocalDateTime expiryDate = LocalDateTime.now().plusHours(expiryHours);
        LocalDateTime now = LocalDateTime.now();

        VerificationTokens data = new VerificationTokens(
                null, token, userId, expiryDate, now);

        VerificationTokens saved = tokenDatastore.insert(data);
        return mapper.toModel(saved);
    }

    @Transactional
    public void deleteByToken(String token) {
        tokenDatastore.deleteByToken(token);
    }

    @Transactional
    public void deleteByUserId(Long userId) {
        tokenDatastore.deleteByUserId(userId);
    }
}
