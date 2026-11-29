package io.github.susimsek.springbootmonitoring.service;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/** Performs direct Redis commands for the Redis tracing demonstration. */
@Service
@RequiredArgsConstructor
public class RedisDemoService {

    private static final String KEY_PREFIX = "demo:trace:";

    private final StringRedisTemplate redisTemplate;

    public void store(String key, String value) {
        redisTemplate.opsForValue().set(KEY_PREFIX + key, value);
    }

    public Optional<String> find(String key) {
        return Optional.ofNullable(redisTemplate.opsForValue().get(KEY_PREFIX + key));
    }
}
