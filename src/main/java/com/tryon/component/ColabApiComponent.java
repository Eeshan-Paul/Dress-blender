package com.tryon.component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Base64;
import java.util.Map;

/**
 * Component — ColabApiComponent
 *
 * Calls the IDM-VTON FastAPI server running on Google Colab (via ngrok).
 * Renamed from {@code ColabApiService}.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ColabApiComponent {

    private final WebClient.Builder webClientBuilder;

    @Value("${app.ai.colab.ngrok-url}")
    private String ngrokUrl;

    public Mono<String> runTryon(byte[] personBytes, byte[] garmentBytes, String garmentDescription) {
        String personB64 = Base64.getEncoder().encodeToString(personBytes);
        String garmentB64 = Base64.getEncoder().encodeToString(garmentBytes);

        WebClient client = webClientBuilder
                .baseUrl(ngrokUrl)
                .codecs(cfg -> cfg.defaultCodecs().maxInMemorySize(20 * 1024 * 1024))
                .build();

        return client.post()
                .uri("/tryon")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                        "person_image_b64", personB64,
                        "garment_image_b64", garmentB64,
                        "garment_description", garmentDescription,
                        "denoise_steps", 30,
                        "seed", 42))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> (String) response.get("result_image_b64"))
                .timeout(Duration.ofMinutes(5))
                .onErrorResume(e -> {
                    log.error("Error calling Colab API", e);
                    return Mono.error(new RuntimeException(
                            "Failed to generate image via Colab: " + e.getMessage()));
                });
    }
}
