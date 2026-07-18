package com.tryon.builder.mapper;

import com.tryon.component.model.UserModel;
import com.tryon.datastore.model.tables.pojos.Users;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Optional;

@Mapper(componentModel = "spring")
public interface UserDatastoreMapper {

    Users toData(UserModel model);

    UserModel toModel(Users data);

    default Optional<UserModel> toModelOptional(Optional<Users> dataOptional) {
        return dataOptional.map(this::toModel);
    }
}
