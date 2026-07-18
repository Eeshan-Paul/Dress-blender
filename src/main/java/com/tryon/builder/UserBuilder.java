package com.tryon.builder;

import com.tryon.builder.mapper.UserDatastoreMapper;
import com.tryon.component.model.UserModel;
import com.tryon.datastore.UserDatastore;
import com.tryon.datastore.model.tables.pojos.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Builder — UserBuilder
 *
 * Sits between the {@link com.tryon.component.UserComponent} (business layer)
 * and the {@link UserDatastore} (database layer).
 *
 * <p>
 * Responsibilities:
 * <ol>
 * <li>Map {@link UserModel} → {@link Users} via
 * {@link UserDatastoreMapper}</li>
 * <li>Delegate the actual query to {@link UserDatastore}</li>
 * <li>Map the returned {@link Users} → {@link UserModel}</li>
 * </ol>
 *
 * <p>
 * The component layer never imports anything from {@code datastore.*}.
 */
@Component
@RequiredArgsConstructor
public class UserBuilder {

    private final UserDatastore userDatastore;
    private final UserDatastoreMapper mapper;

    // ------------------------------------------------------------------ //
    // Read //
    // ------------------------------------------------------------------ //

    @Transactional(readOnly = true)
    public Optional<UserModel> findByEmail(String email) {
        return userDatastore.findByEmail(email).map(mapper::toModel);
    }

    @Transactional(readOnly = true)
    public Optional<UserModel> findByGoogleId(String googleId) {
        return userDatastore.findByGoogleId(googleId).map(mapper::toModel);
    }

    @Transactional(readOnly = true)
    public Optional<UserModel> findById(Long id) {
        return userDatastore.findById(id).map(mapper::toModel);
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userDatastore.existsByEmail(email);
    }

    // ------------------------------------------------------------------ //
    // Write //
    // ------------------------------------------------------------------ //

    @Transactional
    public UserModel insert(UserModel userModel) {
        Users data = mapper.toData(userModel);
        Users saved = userDatastore.insert(data);
        return mapper.toModel(saved);
    }

    @Transactional
    public void update(UserModel userModel) {
        userDatastore.update(mapper.toData(userModel));
    }

    @Transactional
    public void updateDriveFolderId(Long userId, String folderId) {
        userDatastore.updateDriveFolderId(userId, folderId);
    }

    @Transactional
    public void updateProfileDriveId(Long userId, String profileDriveId) {
        userDatastore.updateProfileDriveId(userId, profileDriveId);
    }

    @Transactional
    public void enableUser(Long userId) {
        userDatastore.enableUser(userId);
    }
}
