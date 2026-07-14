package com.tryon.controller;

import com.tryon.dto.JobStatusDto;
import com.tryon.entity.AppUser;
import com.tryon.entity.TryOnJob;
import com.tryon.service.TryOnService;
import com.tryon.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.tryon.repository.TryOnJobRepository;

import java.security.Principal;

@Controller
@RequestMapping("/tryon")
@RequiredArgsConstructor
public class TryOnController {

    private final TryOnService tryOnService;
    private final UserService userService;
    private final TryOnJobRepository tryOnJobRepository;

    @PostMapping("/submit")
    public String submitTryOn(@RequestParam("garmentId") Long garmentId,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        AppUser user = userService.findByEmail(principal.getName());
        
        if (user.getProfileDriveId() == null) {
            redirectAttributes.addFlashAttribute("error", "Please upload a profile picture first.");
            return "redirect:/dashboard";
        }

        // Check cache
        TryOnJob cachedJob = tryOnService.getCachedJob(user.getId(), garmentId);
        if (cachedJob != null) {
            return "redirect:/tryon/result/" + cachedJob.getJobId();
        }

        TryOnJob newJob = tryOnService.createPendingJob(user.getId(), garmentId, user.getProfileDriveId());
        
        // Kick off async processing
        tryOnService.processTryOnJob(newJob.getJobId(), user.getEmail(), user.getDriveFolderId());

        return "redirect:/tryon/result/" + newJob.getJobId();
    }

    @GetMapping("/result/{jobId}")
    public String viewResult(@PathVariable String jobId, Model model) {
        model.addAttribute("jobId", jobId);
        return "tryon/result";
    }

    @GetMapping("/api/status/{jobId}")
    @ResponseBody
    public ResponseEntity<JobStatusDto> getJobStatus(@PathVariable String jobId) {
        return tryOnJobRepository.findById(jobId)
                .map(job -> new JobStatusDto(
                        job.getStatus().name(),
                        job.getJobId(),
                        job.getResultUrl(),
                        job.getResultDriveId(),
                        job.getErrorMessage()
                ))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
