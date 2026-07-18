package com.tryon.activity.mapper;

import com.tryon.activity.model.RegisterRequest;
import com.tryon.activity.model.UserResponse;
import com.tryon.component.model.UserModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper — Activity ↔ Component boundary for User.
 *
 * <p>
 * Translates between HTTP-layer models ({@code activity.model}) and the
 * business-layer model ({@code component.model}). MapStruct generates the
 * implementation at compile time; the bean is injected by Spring.
 *
 * <p>
 * Usage:
 * 
 * <pre>
 * // In AuthActivity:
 * UserModel userModel = userActivityMapper.toUserModel(registerRequest);
 * userComponent.registerUser(userModel);
 *
 * // In DashboardActivity:
 * UserResponse response = userActivityMapper.toUserResponse(userModel);
 * model.addAttribute("user", response);
 * </pre>
 */
@Mapper
public interface UserActivityMapper {

    /**
     * Maps a registration request into a new (unpersisted) UserModel.
     * id, googleId, passwordHash etc. are set by the component layer.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "googleId", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "profilePicture", ignore = true)
    @Mapping(target = "profileDriveId", ignore = true)
    @Mapping(target = "driveFolderId", ignore = true)
    @Mapping(target = "enabled", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(source = "fullName", target = "name")
    UserModel toUserModel(RegisterRequest request);

    /**
     * Maps a persisted UserModel into a safe HTTP response (no password hash).
     */
    UserResponse toUserResponse(UserModel userModel);
}
