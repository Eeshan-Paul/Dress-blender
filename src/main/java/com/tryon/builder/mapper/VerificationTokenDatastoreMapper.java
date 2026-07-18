package com.tryon.builder.mapper;

import com.tryon.component.model.VerificationTokenModel;
import com.tryon.datastore.model.tables.pojos.VerificationTokens;
import org.mapstruct.Mapper;

import java.util.Optional;

@Mapper(componentModel = "spring")
public interface VerificationTokenDatastoreMapper {

    VerificationTokens toData(VerificationTokenModel model);

    VerificationTokenModel toModel(VerificationTokens data);

    default Optional<VerificationTokenModel> toModelOptional(Optional<VerificationTokens> dataOptional) {
        return dataOptional.map(this::toModel);
    }
}
