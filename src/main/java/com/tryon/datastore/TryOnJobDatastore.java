package com.tryon.datastore;

import com.tryon.datastore.model.tables.pojos.TryOnJobs;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import static com.tryon.datastore.model.Tables.TRY_ON_JOBS;

@Repository
@RequiredArgsConstructor
public class TryOnJobDatastore {

        private final DSLContext dsl;

        public TryOnJobs insert(TryOnJobs data) {
                return dsl.insertInto(TRY_ON_JOBS)
                                .set(dsl.newRecord(TRY_ON_JOBS, data))
                                .returning()
                                .fetchOneInto(TryOnJobs.class);
        }

        public void update(TryOnJobs data) {
                dsl.update(TRY_ON_JOBS)
                                .set(dsl.newRecord(TRY_ON_JOBS, data))
                                .where(TRY_ON_JOBS.JOB_ID.eq(data.getJobId()))
                                .execute();
        }

        public Optional<TryOnJobs> findByJobId(String jobId) {
                return dsl.selectFrom(TRY_ON_JOBS)
                                .where(TRY_ON_JOBS.JOB_ID.eq(jobId))
                                .fetchOptionalInto(TryOnJobs.class);
        }

        public Optional<TryOnJobs> findByUserIdAndGarmentId(Long userId, Long garmentId) {
                return dsl.selectFrom(TRY_ON_JOBS)
                                .where(TRY_ON_JOBS.USER_ID.eq(userId))
                                .and(TRY_ON_JOBS.GARMENT_ID.eq(garmentId))
                                .fetchOptionalInto(TryOnJobs.class);
        }

        public void deleteByJobId(String jobId) {
                dsl.deleteFrom(TRY_ON_JOBS)
                                .where(TRY_ON_JOBS.JOB_ID.eq(jobId))
                                .execute();
        }
}
