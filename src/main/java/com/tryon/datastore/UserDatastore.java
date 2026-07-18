package com.tryon.datastore;

import com.tryon.datastore.model.Tables;
import com.tryon.datastore.model.tables.pojos.Users;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import static com.tryon.datastore.model.Tables.USERS;

@Repository
@RequiredArgsConstructor
public class UserDatastore {

        private final DSLContext dsl;

        public Users insert(Users data) {
                return dsl.insertInto(USERS)
                                .set(dsl.newRecord(USERS, data))
                                .returning()
                                .fetchOneInto(Users.class);
        }

        public void update(Users data) {
                dsl.update(USERS)
                                .set(dsl.newRecord(USERS, data))
                                .where(USERS.ID.eq(data.getId()))
                                .execute();
        }

        public Optional<Users> findById(Long id) {
                return dsl.selectFrom(USERS)
                                .where(USERS.ID.eq(id))
                                .fetchOptionalInto(Users.class);
        }

        public Optional<Users> findByEmail(String email) {
                return dsl.selectFrom(USERS)
                                .where(USERS.EMAIL.eq(email))
                                .fetchOptionalInto(Users.class);
        }

        public boolean existsByEmail(String email) {
                return dsl.fetchExists(
                                dsl.selectFrom(USERS)
                                                .where(USERS.EMAIL.eq(email)));
        }

        public Optional<Users> findByGoogleId(String googleId) {
                return dsl.selectFrom(USERS)
                                .where(USERS.GOOGLE_ID.eq(googleId))
                                .fetchOptionalInto(Users.class);
        }

        public void updateDriveFolderId(Long userId, String folderId) {
                dsl.update(USERS)
                                .set(USERS.DRIVE_FOLDER_ID, folderId)
                                .where(USERS.ID.eq(userId))
                                .execute();
        }

        public void updateProfileDriveId(Long userId, String profileDriveId) {
                dsl.update(USERS)
                                .set(USERS.PROFILE_DRIVE_ID, profileDriveId)
                                .where(USERS.ID.eq(userId))
                                .execute();
        }

        public void enableUser(Long userId) {
                dsl.update(USERS)
                                .set(USERS.ENABLED, true)
                                .where(USERS.ID.eq(userId))
                                .execute();
        }
}
