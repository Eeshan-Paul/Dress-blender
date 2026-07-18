package com.tryon.builder;

import com.tryon.builder.mapper.GarmentDatastoreMapper;
import com.tryon.component.model.GarmentModel;
import com.tryon.datastore.GarmentDatastore;
import com.tryon.datastore.model.tables.pojos.Garments;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Builder — GarmentBuilder
 *
 * Bridges GarmentComponent and GarmentDatastore.
 */
@Service
@RequiredArgsConstructor
public class GarmentBuilder {

    private final GarmentDatastore garmentDatastore;
    private final GarmentDatastoreMapper mapper;

    @Transactional(readOnly = true)
    public Optional<GarmentModel> findById(Long id) {
        Optional<Garments> dataOpt = garmentDatastore.findById(id);
        return mapper.toModelOptional(dataOpt);
    }

    @Transactional(readOnly = true)
    public List<GarmentModel> findByUserIdOrderByUploadedAtDesc(Long userId) {
        List<Garments> dataList = garmentDatastore.findByUserIdOrderByUploadedAtDesc(userId);
        return mapper.toModelList(dataList);
    }

    @Transactional
    public GarmentModel insert(GarmentModel garmentModel) {
        Garments data = mapper.toData(garmentModel);
        Garments saved = garmentDatastore.insert(data);
        return mapper.toModel(saved);
    }

    @Transactional
    public void delete(Long id) {
        garmentDatastore.delete(id);
    }
}
