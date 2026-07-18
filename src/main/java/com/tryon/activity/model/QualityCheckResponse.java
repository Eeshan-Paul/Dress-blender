package com.tryon.activity.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity-layer response model for an image quality check result.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QualityCheckResponse {

    private boolean acceptable;
    private List<String> warnings = new ArrayList<>();
}
