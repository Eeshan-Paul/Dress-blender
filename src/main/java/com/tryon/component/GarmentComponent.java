package com.tryon.component;

import com.tryon.activity.model.QualityCheckResponse;
import com.tryon.builder.GarmentBuilder;
import com.tryon.component.model.GarmentCategory;
import com.tryon.component.model.GarmentModel;
import com.tryon.component.model.UserModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Component — GarmentComponent
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class GarmentComponent {

    private final GarmentBuilder garmentBuilder;
    private final ImageQualityComponent imageQualityComponent;
    private final GoogleDriveComponent googleDriveComponent;

    public GarmentModel uploadGarment(UserModel user,
            MultipartFile file,
            String name,
            GarmentCategory category) throws Exception {
        QualityCheckResponse quality = imageQualityComponent.checkQuality(file);
        if (!quality.isAcceptable()) {
            throw new IllegalArgumentException(String.join(", ", quality.getWarnings()));
        }

        String driveFileId = googleDriveComponent.uploadFile(
                user.getEmail(),
                file.getBytes(),
                "garment_" + user.getId() + "_" + file.getOriginalFilename(),
                file.getContentType(),
                user.getDriveFolderId());

        String publicUrl = googleDriveComponent.makePublic(user.getEmail(), driveFileId);

        GarmentModel garment = GarmentModel.builder()
                .userId(user.getId())
                .driveFileId(driveFileId)
                .publicUrl(publicUrl)
                .name(name)
                .category(category)
                .qualityWarning(!quality.getWarnings().isEmpty())
                .uploadedAt(LocalDateTime.now())
                .build();

        GarmentModel saved = garmentBuilder.insert(garment);
        log.info("Garment {} saved for user {}", saved.getId(), user.getEmail());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<GarmentModel> findByUserId(Long userId) {
        return garmentBuilder.findByUserIdOrderByUploadedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public GarmentModel findById(Long id) {
        return garmentBuilder.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Garment not found: " + id));
    }
}
