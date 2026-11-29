package io.github.susimsek.springbootmonitoring.web;

import static org.springframework.http.HttpStatus.NOT_FOUND;

import io.github.susimsek.springbootmonitoring.client.JsonPlaceholderApi;
import io.github.susimsek.springbootmonitoring.client.UpstreamPost;
import io.github.susimsek.springbootmonitoring.config.cache.CacheNames;
import io.github.susimsek.springbootmonitoring.service.DemoService;
import io.github.susimsek.springbootmonitoring.service.DemoService.WorkResult;
import io.github.susimsek.springbootmonitoring.service.RedisDemoService;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/demo")
@RequiredArgsConstructor
@Slf4j
@Tag(
        name = "Observability demos",
        description = "Routes for cache, HTTP client, metrics, traces and errors")
public class DemoController {

    private final DemoService demoService;
    private final RedisDemoService redisDemoService;
    private final JsonPlaceholderApi upstreamApi;
    private final ObservationRegistry observationRegistry;

    @GetMapping("/work")
    @Operation(summary = "Run timed work to create a custom metric and trace span")
    public WorkResult doWork(@RequestParam(defaultValue = "100") long delayMs) {
        return demoService.doWork(delayMs);
    }

    @GetMapping("/cache/{key}")
    @Operation(summary = "Read a value through the in-memory Caffeine cache")
    public Map<String, String> cachedValue(@PathVariable String key) {
        return Observation.createNotStarted("demo.cache", observationRegistry)
                .lowCardinalityKeyValue("cache.name", CacheNames.DEMO)
                .observe(() -> Map.of("key", key, "value", demoService.cacheValue(key)));
    }

    @PutMapping("/redis/{key}")
    @Operation(summary = "Write a value directly to Redis to demonstrate a Redis SET span")
    public Map<String, String> storeRedisValue(
            @PathVariable String key, @RequestBody String value) {
        return Observation.createNotStarted("demo.redis", observationRegistry)
                .lowCardinalityKeyValue("redis.operation", "set")
                .observe(
                        () -> {
                            redisDemoService.store(key, value);
                            return Map.of("key", key, "value", value);
                        });
    }

    @GetMapping("/redis/{key}")
    @Operation(summary = "Read a value directly from Redis to demonstrate a Redis GET span")
    public Map<String, String> readRedisValue(@PathVariable String key) {
        return Observation.createNotStarted("demo.redis", observationRegistry)
                .lowCardinalityKeyValue("redis.operation", "get")
                .observe(
                        () ->
                                redisDemoService
                                        .find(key)
                                        .map(value -> Map.of("key", key, "value", value))
                                        .orElseThrow(
                                                () ->
                                                        new ResponseStatusException(
                                                                NOT_FOUND,
                                                                "Redis demo key was not found")));
    }

    @GetMapping("/upstream/{id}")
    @Operation(summary = "Call JSONPlaceholder through a Spring HTTP Interface and RestClient")
    public UpstreamPost callUpstream(@PathVariable long id) {
        return upstreamApi.findPost(id);
    }

    @GetMapping("/failure")
    @Operation(summary = "Raise a deliberate exception to demonstrate error logs and traces")
    public Map<String, String> intentionalFailure() {
        log.warn("Intentional demo failure requested");
        throw new IllegalStateException("Intentional demo exception for logs and traces");
    }
}
