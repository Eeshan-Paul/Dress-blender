package com.tryon.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "garments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Garment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String driveFileId;

    @Column(columnDefinition = "TEXT")
    private String publicUrl;

    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GarmentCategory category;

    @Builder.Default
    private boolean qualityWarning = false;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime uploadedAt = LocalDateTime.now();

    public enum GarmentCategory {
        UPPER_BODY, LOWER_BODY, DRESSES
    }
}
