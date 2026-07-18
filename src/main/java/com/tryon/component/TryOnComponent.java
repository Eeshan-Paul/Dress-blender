package com.tryon.component;

import com.tryon.builder.TryOnJobBuilder;
import com.tryon.component.model.GarmentModel;
import com.tryon.component.model.JobStatus;
import com.tryon.component.model.TryOnJobModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Component — TryOnComponent
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TryOnComponent {

    private final TryOnJobBuilder tryOnJobBuilder;
    private final GarmentComponent garmentComponent;
    private final GoogleDriveComponent googleDriveComponent;
    private final ColabApiComponent colabApiComponent;
    private final GradioApiComponent gradioApiComponent;

    @Value("${app.ai.mode}")
    private String aiMode;

    public TryOnJobModel getOrCreateJob(Long userId, Long garmentId, String personDriveId) {
        Optional<TryOnJobModel> existing = tryOnJobBuilder.findByUserIdAndGarmentId(userId, garmentId);

        if (existing.isPresent() && existing.get().getStatus() != JobStatus.FAILED) {
            return existing.get();
        }

        existing.ifPresent(j -> tryOnJobBuilder.deleteByJobId(j.getJobId()));

        TryOnJobModel newJob = TryOnJobModel.builder()
                .jobId(UUID.randomUUID().toString())
                .userId(userId)
                .garmentId(garmentId)
                .personDriveId(personDriveId)
                .status(JobStatus.PENDING)
                .aiMode(aiMode)
                .createdAt(LocalDateTime.now())
                .build();

        return tryOnJobBuilder.insert(newJob);
    }

    @Transactional(readOnly = true)
    public Optional<TryOnJobModel> findByJobId(String jobId) {
        return tryOnJobBuilder.findByJobId(jobId);
    }

    @Async("vtonExecutor")
    public CompletableFuture<Void> processJob(String jobId, String userEmail, String driveFolderId) {
        log.info("Starting AI processing for job {}", jobId);

        TryOnJobModel job = tryOnJobBuilder.findByJobId(jobId).orElseThrow();
        job.setStatus(JobStatus.PROCESSING);
        tryOnJobBuilder.update(job);

        try {
            GarmentModel garment = garmentComponent.findById(job.getGarmentId());

            byte[] personBytes = googleDriveComponent.downloadFile(userEmail, job.getPersonDriveId());
            byte[] garmentBytes = googleDriveComponent.downloadFile(userEmail, garment.getDriveFileId());

            byte[] resultBytes = switch (aiMode.toLowerCase()) {
                case "gradio" -> {
                    log.info("Using HF Spaces / Gradio API for job {}", jobId);
                    String resultUrl = gradioApiComponent.runTryon(personBytes, garmentBytes,
                            garment.getName()).block();
                    yield downloadFromUrl(resultUrl);
                }
                default -> {
                    log.info("Using Colab API for job {}", jobId);
                    String b64 = colabApiComponent.runTryon(personBytes, garmentBytes,
                            garment.getName()).block();
                    yield Base64.getDecoder().decode(b64);
                }
            };

            String driveFileId = googleDriveComponent.uploadFile(
                    userEmail, resultBytes,
                    "result-" + jobId + ".png", "image/png", driveFolderId);
            String drivePublicUrl = googleDriveComponent.makePublic(userEmail, driveFileId);

            job.setStatus(JobStatus.COMPLETED);
            job.setResultDriveId(driveFileId);
            job.setResultUrl(drivePublicUrl);
            job.setCompletedAt(LocalDateTime.now());
            tryOnJobBuilder.update(job);

            log.info("Completed job {}", jobId);

        } catch (Exception e) {
            log.error("Failed to process job {}", jobId, e);
            job.setStatus(JobStatus.FAILED);
            job.setErrorMessage(e.getMessage());
            job.setCompletedAt(LocalDateTime.now());
            tryOnJobBuilder.update(job);
        }

        return CompletableFuture.completedFuture(null);
    }

    private byte[] downloadFromUrl(String url) {
        org.springframework.web.reactive.function.client.WebClient wc = org.springframework.web.reactive.function.client.WebClient
                .create();
        return wc.get().uri(url).retrieve().bodyToMono(byte[].class).block();
    }
}
