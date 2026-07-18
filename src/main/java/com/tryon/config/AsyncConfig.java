package com.tryon.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuration — AsyncConfig
 *
 * Configures the virtual-try-on thread pool executor used by
 * {@link com.tryon.component.TryOnComponent#processJob}.
 * Pool sizes are driven by application.yml so they can be tuned per
 * environment.
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    @Value("${app.executor.core-pool-size:3}")
    private int corePoolSize;

    @Value("${app.executor.max-pool-size:10}")
    private int maxPoolSize;

    @Value("${app.executor.queue-capacity:50}")
    private int queueCapacity;

    @Bean(name = "vtonExecutor")
    public Executor vtonExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix("VtonJob-");
        executor.initialize();
        return executor;
    }
}
