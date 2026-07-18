package com.tryon.activity;

import com.tryon.activity.model.GarmentUploadRequest;
import com.tryon.activity.model.QualityCheckResponse;
import com.tryon.component.GarmentComponent;
import com.tryon.component.GoogleDriveComponent;
import com.tryon.component.ImageQualityComponent;
import com.tryon.component.UserComponent;
import com.tryon.component.model.UserModel;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Activity — UploadActivity
 */
@Controller
@RequestMapping("/upload")
@RequiredArgsConstructor
@Slf4j
public class UploadActivity {

    private final UserComponent userComponent;
    private final GarmentComponent garmentComponent;
    private final GoogleDriveComponent googleDriveComponent;
    private final ImageQualityComponent imageQualityComponent;

    @GetMapping("/garment")
    public String showUploadForm(Model model) {
        model.addAttribute("garmentUploadRequest", new GarmentUploadRequest());
        return "upload/garment";
    }

    @PostMapping("/profile")
    public String uploadProfile(@RequestParam("file") MultipartFile file,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            UserModel user = userComponent.findByEmail(principal.getName());

            QualityCheckResponse quality = imageQualityComponent.checkQuality(file);
            if (!quality.isAcceptable()) {
                redirectAttributes.addFlashAttribute("error", String.join(", ", quality.getWarnings()));
                return "redirect:/dashboard";
            }

            ensureDriveFolder(user);
            user = userComponent.findByEmail(principal.getName());

            String driveFileId = googleDriveComponent.uploadFile(
                    user.getEmail(),
                    file.getBytes(),
                    "profile_" + user.getId() + "_" + file.getOriginalFilename(),
                    file.getContentType(),
                    user.getDriveFolderId());

            userComponent.updateProfileDriveId(user.getId(), driveFileId);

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
            @Valid @ModelAttribute("garmentUploadRequest") GarmentUploadRequest req,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            UserModel user = userComponent.findByEmail(principal.getName());
            ensureDriveFolder(user);
            user = userComponent.findByEmail(principal.getName());

            garmentComponent.uploadGarment(user, file, req.getName(), req.getCategory());

            redirectAttributes.addFlashAttribute("success", "Garment uploaded successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/upload/garment";
        } catch (Exception e) {
            log.error("Failed to upload garment", e);
            redirectAttributes.addFlashAttribute("error", "Failed to upload file: " + e.getMessage());
            return "redirect:/upload/garment";
        }
        return "redirect:/dashboard";
    }

    private void ensureDriveFolder(UserModel user) throws Exception {
        if (user.getDriveFolderId() == null) {
            String folderId = googleDriveComponent.createAppFolder(user.getEmail(), "DressBlender");
            userComponent.updateDriveFolderId(user.getId(), folderId);
        }
    }
}
