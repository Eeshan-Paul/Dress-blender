package com.tryon.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuration — WebClientConfig
 *
 * Defines the {@link WebClient} beans used by API components.
 */
@Configuration
public class WebClientConfig {

    @Value("${app.ai.gradio.hf-space-url:https://yisol-idm-vton.hf.space}")
    private String gradioBaseUrl;

    @Value("${app.ai.gradio.hf-token:}")
    private String hfToken;

    /**
     * Shared WebClient for the Gradio / HuggingFace Spaces endpoint.
     * Buffer size increased to handle base64-encoded image payloads.
     */
    @Bean
    public WebClient gradioWebClient() {
        WebClient.Builder builder = WebClient.builder()
                .baseUrl(gradioBaseUrl)
                .codecs(cfg -> cfg.defaultCodecs().maxInMemorySize(20 * 1024 * 1024)); // 20 MB

        if (hfToken != null && !hfToken.isBlank()) {
            builder.defaultHeader("Authorization", "Bearer " + hfToken);
        }

        return builder.build();
    }
}
