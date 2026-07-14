package com.tryon.controller;

import com.tryon.dto.QualityCheckDto;
import com.tryon.entity.AppUser;
import com.tryon.entity.Garment;
import com.tryon.repository.GarmentRepository;
import com.tryon.service.GoogleDriveService;
import com.tryon.service.ImageQualityService;
import com.tryon.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/upload")
@RequiredArgsConstructor
@Slf4j
public class UploadController {

    private final UserService userService;
    private final GarmentRepository garmentRepository;
    private final GoogleDriveService googleDriveService;
    private final ImageQualityService imageQualityService;

    @GetMapping("/garment")
    public String showUploadForm() {
        return "upload/garment";
    }

    @PostMapping("/profile")
    public String uploadProfile(@RequestParam("file") MultipartFile file,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
        try {
            AppUser user = userService.findByEmail(principal.getName());
            
            QualityCheckDto quality = imageQualityService.checkQuality(file);
            if (!quality.isAcceptable()) {
                redirectAttributes.addFlashAttribute("error", String.join(", ", quality.getWarnings()));
                return "redirect:/dashboard";
            }

            ensureDriveFolder(user);
            
            String driveFileId = googleDriveService.uploadFile(
                    user.getEmail(), 
                    file.getBytes(), 
                    "profile_" + user.getId() + "_" + file.getOriginalFilename(),
                    file.getContentType(),
                    user.getDriveFolderId()
            );

            user.setProfileDriveId(driveFileId);
            userService.updateDriveFolderId(user.getId(), user.getDriveFolderId()); // just to trigger save, in real app add updateProfileDriveId

            redirectAttributes.addFlashAttribute("success", "Profile picture updated successfully!");
            if (!quality.getWarnings().isEmpty()) {
                redirectAttributes.addFlashAttribute("warning", String.join(", ", quality.getWarnings()));
            }
        } catch (Exception e) {
            log.error("Failed to upload profile picture", e);
            redirectAttributes.addFlashAttribute("error", "Failed to upload file: " + e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/garment")
    public String uploadGarment(@RequestParam("file") MultipartFile file,
                                @RequestParam("name") String name,
                                @RequestParam("category") Garment.GarmentCategory category,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
        try {
            AppUser user = userService.findByEmail(principal.getName());
            
            QualityCheckDto quality = imageQualityService.checkQuality(file);
            if (!quality.isAcceptable()) {
                redirectAttributes.addFlashAttribute("error", String.join(", ", quality.getWarnings()));
                return "redirect:/upload/garment";
            }

            ensureDriveFolder(user);
            
            String driveFileId = googleDriveService.uploadFile(
                    user.getEmail(), 
                    file.getBytes(), 
                    "garment_" + user.getId() + "_" + file.getOriginalFilename(),
                    file.getContentType(),
                    user.getDriveFolderId()
            );
            
            String publicUrl = googleDriveService.makePublic(user.getEmail(), driveFileId);

            Garment garment = Garment.builder()
                    .userId(user.getId())
                    .driveFileId(driveFileId)
                    .publicUrl(publicUrl)
                    .name(name)
                    .category(category)
                    .qualityWarning(!quality.getWarnings().isEmpty())
                    .build();
            
            garmentRepository.save(garment);

            redirectAttributes.addFlashAttribute("success", "Garment uploaded successfully!");
            if (!quality.getWarnings().isEmpty()) {
                redirectAttributes.addFlashAttribute("warning", String.join(", ", quality.getWarnings()));
            }
        } catch (Exception e) {
            log.error("Failed to upload garment", e);
            redirectAttributes.addFlashAttribute("error", "Failed to upload file: " + e.getMessage());
            return "redirect:/upload/garment";
        }
        return "redirect:/dashboard";
    }

    private void ensureDriveFolder(AppUser user) throws Exception {
        if (user.getDriveFolderId() == null) {
            String folderId = googleDriveService.createAppFolder(user.getEmail(), "VirtualTryOn");
            userService.updateDriveFolderId(user.getId(), folderId);
            user.setDriveFolderId(folderId);
        }
    }
}
