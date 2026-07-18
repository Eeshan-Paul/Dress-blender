package com.tryon.activity.mapper;

import com.tryon.activity.model.JobStatusResponse;
import com.tryon.component.model.TryOnJobModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper — Activity ↔ Component boundary for TryOnJob.
 *
 * <p>
 * Used in TryOnActivity to convert a job model into a JSON-safe response:
 * 
 * <pre>
 * JobStatusResponse response = tryOnActivityMapper.toJobStatusResponse(jobModel);
 * </pre>
 */
@Mapper
public interface TryOnActivityMapper {

    @Mapping(source = "status", target = "status", qualifiedByName = {})
    JobStatusResponse toJobStatusResponse(TryOnJobModel jobModel);
}
