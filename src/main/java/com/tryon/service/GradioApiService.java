package com.tryon.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;

@Service
@RequiredArgsConstructor
@Slf4j
public class GradioApiService {

    private final WebClient gradioWebClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String TRYON_ENDPOINT = "/gradio_api/call/tryon";

    public Mono<String> runTryon(byte[] personBytes, byte[] garmentBytes, String garmentDescription) {
        String personB64 = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(personBytes);
        String garmentB64 = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(garmentBytes);

        Map<String, Object> personImageObj = Map.of(
                "background", personB64,
                "layers", List.of(),
                "composite", (Object) null
        );

        List<Object> dataArray = List.of(
                personImageObj,
                garmentB64,
                garmentDescription != null ? garmentDescription : "",
                true,
                false,
                30,
                42
        );

        return gradioWebClient.post()
                .uri(TRYON_ENDPOINT)
                .bodyValue(Map.of("data", dataArray))
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        res -> res.bodyToMono(String.class)
                                .flatMap(body -> Mono.error(new RuntimeException("Gradio error: " + body))))
                .bodyToMono(Map.class)
                .flatMap(callResp -> {
                    String eventId = (String) callResp.get("event_id");
                    log.info("Gradio event_id: {}", eventId);
                    return pollGradioResult(eventId);
                });
    }

    private Mono<String> pollGradioResult(String eventId) {
        return gradioWebClient.get()
                .uri(TRYON_ENDPOINT + "/" + eventId)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .bodyToFlux(ServerSentEvent.class)
                .doOnNext(event -> log.debug("SSE event: {} | data: {}", event.event(), event.data()))
                .filter(event -> "complete".equals(event.event()))
                .next()
                .map(event -> extractImageUrl((String) event.data()))
                .timeout(Duration.ofMinutes(5))
                .onErrorResume(TimeoutException.class,
                        e -> Mono.error(new RuntimeException("Gradio IDM-VTON timed out after 5 minutes")));
    }

    private String extractImageUrl(String sseData) {
        try {
            JsonNode root = objectMapper.readTree(sseData);
            JsonNode firstImage = root.get(0).get(0);
            return firstImage.get("url").asText();
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Gradio response: " + sseData, e);
        }
    }
}
