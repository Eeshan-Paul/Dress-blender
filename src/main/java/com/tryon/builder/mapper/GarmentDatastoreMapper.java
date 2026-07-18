package com.tryon.builder.mapper;

import com.tryon.component.model.GarmentCategory;
import com.tryon.component.model.GarmentModel;
import com.tryon.datastore.model.tables.pojos.Garments;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface GarmentDatastoreMapper {

    @Mapping(target = "category", source = "category")
    Garments toData(GarmentModel model);

    @Mapping(target = "category", source = "category")
    GarmentModel toModel(Garments data);

    default Optional<GarmentModel> toModelOptional(Optional<Garments> dataOptional) {
        return dataOptional.map(this::toModel);
    }

    default List<GarmentModel> toModelList(List<Garments> dataList) {
        if (dataList == null)
            return null;
        return dataList.stream().map(this::toModel).collect(Collectors.toList());
    }

    // Enum to String translation for jOOQ DB inserts
    default String categoryToString(GarmentCategory category) {
        return category == null ? null : category.name();
    }

    default GarmentCategory stringToCategory(String category) {
        return category == null ? null : GarmentCategory.valueOf(category);
    }
}
