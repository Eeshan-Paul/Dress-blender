package com.tryon.component.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Component-layer domain model for an AI try-on job.
 * A completed job also serves as a cached result for the same user+garment
 * pair.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TryOnJobModel {

    private String jobId;
    private Long userId;
    private Long garmentId;
    private String personDriveId;
    private String resultDriveId;
    private String resultUrl;
    private JobStatus status;
    private String errorMessage;
    private String aiMode;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
