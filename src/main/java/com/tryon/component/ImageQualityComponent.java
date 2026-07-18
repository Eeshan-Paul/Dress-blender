package com.tryon.component;

import com.tryon.activity.model.QualityCheckResponse;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Component — ImageQualityComponent
 */
@Service
@Slf4j
public class ImageQualityComponent {

    private static final int MIN_WIDTH = 512;
    private static final int MIN_HEIGHT = 512;
    private static final long MIN_SIZE_BYTES = 50 * 1024; // 50 KB

    public QualityCheckResponse checkQuality(MultipartFile file) {
        QualityCheckResponse response = new QualityCheckResponse();
        response.setAcceptable(true);

        if (file.getSize() < MIN_SIZE_BYTES) {
            response.setAcceptable(false);
            response.getWarnings().add("Image size is too small (< 50 KB). Result may be blurry.");
        }

        try (InputStream is = file.getInputStream()) {
            BufferedImage image = ImageIO.read(is);
            if (image != null) {
                if (image.getWidth() < MIN_WIDTH || image.getHeight() < MIN_HEIGHT) {
                    response.setAcceptable(false);
                    response.getWarnings().add(
                            "Image resolution is low (less than 512×512). This will affect AI try-on quality.");
                }
            } else {
                response.setAcceptable(false);
                response.getWarnings().add("Invalid image format.");
            }
        } catch (IOException e) {
            log.error("Failed to read image for quality check", e);
            response.setAcceptable(false);
            response.getWarnings().add("Could not process image.");
        }

        return response;
    }

    public byte[] generateThumbnail(byte[] originalImageBytes) throws IOException {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        Thumbnails.of(new java.io.ByteArrayInputStream(originalImageBytes))
                .size(256, 256)
                .outputFormat("jpg")
                .toOutputStream(os);
        return os.toByteArray();
    }
}
