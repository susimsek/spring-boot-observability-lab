package io.github.susimsek.springbootmonitoring.service;

import io.github.susimsek.springbootmonitoring.config.cache.CacheNames;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DemoService {

    private static final long MAX_DELAY_MILLIS = 2_500;

    private final ObservationRegistry observationRegistry;
    private final Counter workCounter;
    private final Counter cacheLoadCounter;
    private final Timer workTimer;

    public DemoService(ObservationRegistry observationRegistry, MeterRegistry meterRegistry) {
        this.observationRegistry = observationRegistry;
        this.workCounter =
                Counter.builder("app.demo.work.completed")
                        .description("Successful demonstration work operations")
                        .register(meterRegistry);
        this.cacheLoadCounter =
                Counter.builder("app.demo.cache.loads")
                        .description("Caffeine cache misses that computed a value")
                        .register(meterRegistry);
        this.workTimer =
                Timer.builder("app.demo.work.duration")
                        .description("Duration of simulated application work")
                        .register(meterRegistry);
    }

    public WorkResult doWork(long requestedDelayMillis) {
        long delayMillis = Math.clamp(requestedDelayMillis, 0, MAX_DELAY_MILLIS);
        return Observation.createNotStarted("demo.work", observationRegistry)
                .lowCardinalityKeyValue("demo.operation", "simulated-work")
                .observe(
                        () ->
                                workTimer.record(
                                        () -> {
                                            try {
                                                Thread.sleep(delayMillis);
                                            } catch (InterruptedException exception) {
                                                Thread.currentThread().interrupt();
                                                throw new IllegalStateException(
                                                        "Demo work was interrupted", exception);
                                            }
                                            workCounter.increment();
                                            log.info("Demo work completed delayMs={}", delayMillis);
                                            return new WorkResult(
                                                    "completed", delayMillis, Instant.now());
                                        }));
    }

    @Cacheable(cacheNames = CacheNames.DEMO, key = "#key")
    public String cacheValue(String key) {
        cacheLoadCounter.increment();
        log.info("Cache miss; calculating value key={}", key);
        return "value:%s:%s".formatted(key, Instant.now());
    }

    public record WorkResult(String status, long delayMillis, Instant completedAt) {}
}
