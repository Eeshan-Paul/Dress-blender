package com.tryon.activity.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Activity-layer response model for a try-on job's status.
 * Returned as JSON from the polling endpoint consumed by {@code polling.js}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobStatusResponse {

    /** e.g. "PENDING", "PROCESSING", "COMPLETED", "FAILED" */
    private String status;
    private String jobId;
    private String resultUrl;
    private String resultDriveId;
    private String errorMessage;
}
