package com.tryon.activity;

import com.tryon.component.GoogleDriveComponent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

/**
 * Activity — ImageProxyActivity
 *
 * Proxies Google Drive image downloads through the application so that
 * images remain protected by Spring Security authentication.
 */
@RestController
@RequestMapping("/image")
@RequiredArgsConstructor
@Slf4j
public class ImageProxyActivity {

    private final GoogleDriveComponent googleDriveComponent;

    @GetMapping("/{driveId}")
    public ResponseEntity<Resource> getImage(@PathVariable String driveId, Principal principal) {
        try {
            byte[] imageBytes = googleDriveComponent.downloadFile(principal.getName(), driveId);
            ByteArrayResource resource = new ByteArrayResource(imageBytes);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"image.jpg\"")
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(resource);
        } catch (Exception e) {
            log.error("Failed to proxy image {}", driveId, e);
            return ResponseEntity.notFound().build();
        }
    }
}
