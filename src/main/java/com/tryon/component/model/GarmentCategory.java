package com.tryon.component.model;

/**
 * Garment categories supported by the IDM-VTON model.
 * Lives in component.model so it can be used across the business layer
 * without importing datastore or activity packages.
 */
public enum GarmentCategory {
    UPPER_BODY,
    LOWER_BODY,
    DRESSES
}
