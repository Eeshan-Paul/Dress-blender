package com.tryon.activity.model;

import com.tryon.component.model.GarmentCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Activity-layer request model for garment upload.
 */
@Data
public class GarmentUploadRequest {

    @NotBlank(message = "Garment name is required")
    private String name;

    @NotNull(message = "Category is required")
    private GarmentCategory category;
}
