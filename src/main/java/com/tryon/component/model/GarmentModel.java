package com.tryon.component.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Component-layer domain model for a garment uploaded by a user.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GarmentModel {

    private Long id;
    private Long userId;
    private String driveFileId;
    private String publicUrl;
    private String name;
    private GarmentCategory category;
    private boolean qualityWarning;
    private LocalDateTime uploadedAt;
}
