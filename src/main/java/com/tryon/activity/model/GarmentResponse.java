package com.tryon.activity.model;

import com.tryon.component.model.GarmentCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Activity-layer response model for a garment.
 * Used in dashboard and upload views.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GarmentResponse {

    private Long id;
    private String name;
    private GarmentCategory category;
    private String publicUrl;
    private boolean qualityWarning;
    private LocalDateTime uploadedAt;
}
