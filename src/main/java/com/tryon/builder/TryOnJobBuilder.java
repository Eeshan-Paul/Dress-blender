package com.tryon.builder;

import com.tryon.builder.mapper.TryOnJobDatastoreMapper;
import com.tryon.component.model.TryOnJobModel;
import com.tryon.datastore.TryOnJobDatastore;
import com.tryon.datastore.model.tables.pojos.TryOnJobs;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Builder — TryOnJobBuilder
 *
 * Bridges TryOnComponent and TryOnJobDatastore.
 */
@Service
@RequiredArgsConstructor
public class TryOnJobBuilder {

    private final TryOnJobDatastore tryOnJobDatastore;
    private final TryOnJobDatastoreMapper mapper;

    @Transactional(readOnly = true)
    public Optional<TryOnJobModel> findByJobId(String jobId) {
        Optional<TryOnJobs> dataOpt = tryOnJobDatastore.findByJobId(jobId);
        return mapper.toModelOptional(dataOpt);
    }

    @Transactional(readOnly = true)
    public Optional<TryOnJobModel> findByUserIdAndGarmentId(Long userId, Long garmentId) {
        Optional<TryOnJobs> dataOpt = tryOnJobDatastore.findByUserIdAndGarmentId(userId, garmentId);
        return mapper.toModelOptional(dataOpt);
    }

    @Transactional
    public TryOnJobModel insert(TryOnJobModel jobModel) {
        TryOnJobs data = mapper.toData(jobModel);
        TryOnJobs saved = tryOnJobDatastore.insert(data);
        return mapper.toModel(saved);
    }

    @Transactional
    public void update(TryOnJobModel jobModel) {
        TryOnJobs data = mapper.toData(jobModel);
        tryOnJobDatastore.update(data);
    }

    @Transactional
    public void deleteByJobId(String jobId) {
        tryOnJobDatastore.deleteByJobId(jobId);
    }
}
