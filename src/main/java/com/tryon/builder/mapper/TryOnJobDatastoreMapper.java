package com.tryon.builder.mapper;

import com.tryon.component.model.JobStatus;
import com.tryon.component.model.TryOnJobModel;
import com.tryon.datastore.model.tables.pojos.TryOnJobs;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Optional;

@Mapper(componentModel = "spring")
public interface TryOnJobDatastoreMapper {

    @Mapping(target = "status", source = "status")
    TryOnJobs toData(TryOnJobModel model);

    @Mapping(target = "status", source = "status")
    TryOnJobModel toModel(TryOnJobs data);

    default Optional<TryOnJobModel> toModelOptional(Optional<TryOnJobs> dataOptional) {
        return dataOptional.map(this::toModel);
    }

    default String statusToString(JobStatus status) {
        return status == null ? null : status.name();
    }

    default JobStatus stringToStatus(String status) {
        return status == null ? null : JobStatus.valueOf(status);
    }
}
