package com.tryon.controller;

import com.tryon.service.GoogleDriveService;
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

@RestController
@RequestMapping("/image")
@RequiredArgsConstructor
@Slf4j
public class ImageProxyController {

    private final GoogleDriveService googleDriveService;

    @GetMapping("/{driveId}")
    public ResponseEntity<Resource> getImage(@PathVariable String driveId, Principal principal) {
        try {
            // In a production app, you might want to verify if the user has access to this image
            // For now, if they are logged in, we let them download their drive images.
            byte[] imageBytes = googleDriveService.downloadFile(principal.getName(), driveId);
            ByteArrayResource resource = new ByteArrayResource(imageBytes);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"image.jpg\"")
                    // Note: Simplification to assume JPEG, in real app probe content type
                    .contentType(MediaType.IMAGE_JPEG) 
                    .body(resource);

        } catch (Exception e) {
            log.error("Failed to proxy image {}", driveId, e);
            return ResponseEntity.notFound().build();
        }
    }
}
