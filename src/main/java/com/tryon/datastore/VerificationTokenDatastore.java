package com.tryon.datastore;

import com.tryon.datastore.model.tables.pojos.VerificationTokens;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import static com.tryon.datastore.model.Tables.VERIFICATION_TOKENS;

@Repository
@RequiredArgsConstructor
public class VerificationTokenDatastore {

    private final DSLContext dsl;

    public VerificationTokens insert(VerificationTokens data) {
        return dsl.insertInto(VERIFICATION_TOKENS)
                .set(dsl.newRecord(VERIFICATION_TOKENS, data))
                .returning()
                .fetchOneInto(VerificationTokens.class);
    }

    public Optional<VerificationTokens> findByToken(String token) {
        return dsl.selectFrom(VERIFICATION_TOKENS)
                .where(VERIFICATION_TOKENS.TOKEN.eq(token))
                .fetchOptionalInto(VerificationTokens.class);
    }

    public void deleteByToken(String token) {
        dsl.deleteFrom(VERIFICATION_TOKENS)
                .where(VERIFICATION_TOKENS.TOKEN.eq(token))
                .execute();
    }

    public void deleteByUserId(Long userId) {
        dsl.deleteFrom(VERIFICATION_TOKENS)
                .where(VERIFICATION_TOKENS.USER_ID.eq(userId))
                .execute();
    }
}
