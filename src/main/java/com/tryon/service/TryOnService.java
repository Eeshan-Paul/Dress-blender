package com.tryon.service;

import com.tryon.entity.Garment;
import com.tryon.entity.TryOnJob;
import com.tryon.repository.GarmentRepository;
import com.tryon.repository.TryOnJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class TryOnService {

    private final TryOnJobRepository tryOnJobRepository;
    private final GarmentRepository garmentRepository;
    private final GoogleDriveService googleDriveService;
    private final ColabApiService colabApiService;
    private final GradioApiService gradioApiService;

    @Value("${app.ai.mode}")
    private String aiMode;

    public TryOnJob getCachedJob(Long userId, Long garmentId) {
        return tryOnJobRepository.findByUserIdAndGarmentId(userId, garmentId)
                .filter(job -> job.getStatus() == TryOnJob.JobStatus.COMPLETED)
                .orElse(null);
    }

    public TryOnJob createPendingJob(Long userId, Long garmentId, String personDriveId) {
        TryOnJob existingJob = tryOnJobRepository.findByUserIdAndGarmentId(userId, garmentId).orElse(null);
        if (existingJob != null && existingJob.getStatus() != TryOnJob.JobStatus.FAILED) {
            return existingJob;
        }

        TryOnJob job = TryOnJob.builder()
                .jobId(UUID.randomUUID().toString())
                .userId(userId)
                .garmentId(garmentId)
                .personDriveId(personDriveId)
                .status(TryOnJob.JobStatus.PENDING)
                .aiMode(aiMode)
                .build();
        
        if (existingJob != null) {
            tryOnJobRepository.delete(existingJob);
        }

        return tryOnJobRepository.save(job);
    }

    @Async("vtonExecutor")
    public CompletableFuture<Void> processTryOnJob(String jobId, String userEmail, String folderId) {
        log.info("Starting processing for job {}", jobId);
        
        TryOnJob job = tryOnJobRepository.findById(jobId).orElseThrow();
        job.setStatus(TryOnJob.JobStatus.PROCESSING);
        tryOnJobRepository.save(job);

        try {
            Garment garment = garmentRepository.findById(job.getGarmentId()).orElseThrow();

            byte[] personBytes = googleDriveService.downloadFile(userEmail, job.getPersonDriveId());
            byte[] garmentBytes = googleDriveService.downloadFile(userEmail, garment.getDriveFileId());

            String resultImageB64;
            
            if ("gradio".equalsIgnoreCase(aiMode)) {
                log.info("Using HF Spaces Gradio API for job {}", jobId);
                String resultUrl = gradioApiService.runTryon(personBytes, garmentBytes, garment.getName()).block();
                // Download from HF URL to bytes (in a real app you'd fetch it, here we assume it works or modify logic to fetch)
                // For simplicity in this implementation, if Gradio is used, we just save the URL.
                // But we want it in Google Drive. So we should ideally download it.
                // Let's assume we have a utility to download it, or we just save the URL.
                // To keep it simple, we will use WebClient to fetch the URL bytes.
                byte[] resultBytes = downloadImageFromUrl(resultUrl);
                
                String driveFileId = googleDriveService.uploadFile(userEmail, resultBytes, "result-" + jobId + ".png", "image/png", folderId);
                String drivePublicUrl = googleDriveService.makePublic(userEmail, driveFileId);
                
                job.setResultDriveId(driveFileId);
                job.setResultUrl(drivePublicUrl);
                
            } else {
                log.info("Using Colab API for job {}", jobId);
                resultImageB64 = colabApiService.runTryon(personBytes, garmentBytes, garment.getName()).block();
                byte[] resultBytes = Base64.getDecoder().decode(resultImageB64);
                
                String driveFileId = googleDriveService.uploadFile(userEmail, resultBytes, "result-" + jobId + ".png", "image/png", folderId);
                String drivePublicUrl = googleDriveService.makePublic(userEmail, driveFileId);
                
                job.setResultDriveId(driveFileId);
                job.setResultUrl(drivePublicUrl);
            }

            job.setStatus(TryOnJob.JobStatus.COMPLETED);
            job.setCompletedAt(LocalDateTime.now());
            tryOnJobRepository.save(job);
            log.info("Completed job {}", jobId);

        } catch (Exception e) {
            log.error("Failed to process job {}", jobId, e);
            job.setStatus(TryOnJob.JobStatus.FAILED);
            job.setErrorMessage(e.getMessage());
            tryOnJobRepository.save(job);
        }

        return CompletableFuture.completedFuture(null);
    }
    
    private byte[] downloadImageFromUrl(String url) {
        org.springframework.web.reactive.function.client.WebClient client = org.springframework.web.reactive.function.client.WebClient.create();
        return client.get().uri(url)
                .retrieve()
                .bodyToMono(byte[].class)
                .block();
    }
}
