package com.tryon.activity.mapper;

import com.tryon.activity.model.GarmentResponse;
import com.tryon.component.model.GarmentModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * MapStruct mapper — Activity ↔ Component boundary for Garment.
 *
 * <p>
 * Usage in DashboardActivity / UploadActivity:
 * 
 * <pre>
 * List&lt;GarmentResponse&gt; responses = garmentActivityMapper.toGarmentResponseList(models);
 * model.addAttribute("garments", responses);
 * </pre>
 */
@Mapper
public interface GarmentActivityMapper {

    GarmentResponse toGarmentResponse(GarmentModel garmentModel);

    List<GarmentResponse> toGarmentResponseList(List<GarmentModel> garmentModels);
}
