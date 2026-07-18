package com.tryon.datastore;

import com.tryon.datastore.model.tables.pojos.Garments;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import static com.tryon.datastore.model.Tables.GARMENTS;

@Repository
@RequiredArgsConstructor
public class GarmentDatastore {

        private final DSLContext dsl;

        public Garments insert(Garments data) {
                return dsl.insertInto(GARMENTS)
                                .set(dsl.newRecord(GARMENTS, data))
                                .returning()
                                .fetchOneInto(Garments.class);
        }

        public Optional<Garments> findById(Long id) {
                return dsl.selectFrom(GARMENTS)
                                .where(GARMENTS.ID.eq(id))
                                .fetchOptionalInto(Garments.class);
        }

        public List<Garments> findByUserIdOrderByUploadedAtDesc(Long userId) {
                return dsl.selectFrom(GARMENTS)
                                .where(GARMENTS.USER_ID.eq(userId))
                                .orderBy(GARMENTS.UPLOADED_AT.desc())
                                .fetchInto(Garments.class);
        }

        public void delete(Long id) {
                dsl.deleteFrom(GARMENTS)
                                .where(GARMENTS.ID.eq(id))
                                .execute();
        }
}
