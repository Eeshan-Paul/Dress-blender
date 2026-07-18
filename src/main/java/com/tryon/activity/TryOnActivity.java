package com.tryon.activity;

import com.tryon.activity.model.JobStatusResponse;
import com.tryon.activity.mapper.TryOnActivityMapper;
import com.tryon.component.TryOnComponent;
import com.tryon.component.UserComponent;
import com.tryon.component.model.JobStatus;
import com.tryon.component.model.TryOnJobModel;
import com.tryon.component.model.UserModel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Activity — TryOnActivity
 */
@Controller
@RequestMapping("/tryon")
@RequiredArgsConstructor
public class TryOnActivity {

    private final TryOnComponent tryOnComponent;
    private final UserComponent userComponent;
    private final TryOnActivityMapper mapper;

    @PostMapping("/submit")
    public String submitTryOn(@RequestParam("garmentId") Long garmentId,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        UserModel user = userComponent.findByEmail(principal.getName());

        if (user.getProfileDriveId() == null) {
            redirectAttributes.addFlashAttribute("error", "Please upload a profile picture first.");
            return "redirect:/dashboard";
        }

        try {
            TryOnJobModel job = tryOnComponent.getOrCreateJob(
                    user.getId(), garmentId, user.getProfileDriveId());

            if (job.getStatus() == JobStatus.PENDING) {
                tryOnComponent.processJob(job.getJobId(), user.getEmail(), user.getDriveFolderId());
            }

            return "redirect:/tryon/result/" + job.getJobId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to submit try-on: " + e.getMessage());
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/result/{jobId}")
    public String viewResult(@PathVariable String jobId, Model model) {
        model.addAttribute("jobId", jobId);
        return "tryon/result";
    }

    @GetMapping("/api/status/{jobId}")
    @ResponseBody
    public ResponseEntity<JobStatusResponse> getJobStatus(@PathVariable String jobId) {
        return tryOnComponent.findByJobId(jobId)
                .map(mapper::toJobStatusResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
