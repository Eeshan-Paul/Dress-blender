package com.tryon.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "try_on_jobs",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "garment_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TryOnJob {

    @Id
    private String jobId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "garment_id")
    private Long garmentId;

    @Column(name = "person_drive_id")
    private String personDriveId;

    @Column(name = "result_drive_id")
    private String resultDriveId;

    @Column(name = "result_url", columnDefinition = "TEXT")
    private String resultUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private JobStatus status = JobStatus.PENDING;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "ai_mode", length = 20)
    private String aiMode;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public enum JobStatus {
        PENDING, PROCESSING, COMPLETED, FAILED
    }
}
