package io.github.susimsek.springbootmonitoring.config.cache;

import com.github.benmanes.caffeine.jcache.configuration.CaffeineConfiguration;
import io.github.susimsek.springbootmonitoring.config.ApplicationProperties;
import java.util.OptionalLong;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Supplies Caffeine-specific settings to Spring Boot's JCache auto-configuration. */
@Configuration(proxyBeanMethods = false)
@EnableCaching
public class CaffeineCacheConfiguration {

    @Bean
    CaffeineConfiguration<Object, Object> caffeineJCacheConfiguration(
            ApplicationProperties properties) {
        ApplicationProperties.Caffeine caffeine = properties.cache().caffeine();
        CaffeineConfiguration<Object, Object> configuration = new CaffeineConfiguration<>();
        configuration.setMaximumSize(OptionalLong.of(caffeine.maximumSize()));
        configuration.setExpireAfterWrite(OptionalLong.of(caffeine.ttl().toNanos()));
        configuration.setStatisticsEnabled(true);
        configuration.setManagementEnabled(true);
        return configuration;
    }
}
