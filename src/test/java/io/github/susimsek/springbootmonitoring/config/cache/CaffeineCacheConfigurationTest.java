package io.github.susimsek.springbootmonitoring.config.cache;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.benmanes.caffeine.jcache.configuration.CaffeineConfiguration;
import io.github.susimsek.springbootmonitoring.config.ApplicationProperties;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class CaffeineCacheConfigurationTest {

    @Test
    void configuresBootManagedJCacheWithSharedCaffeineSettings() {
        ApplicationProperties properties =
                new ApplicationProperties(
                        new ApplicationProperties.Cache(
                                new ApplicationProperties.Caffeine(Duration.ofMinutes(5), 20)));
        CaffeineConfiguration<Object, Object> configuration =
                new CaffeineCacheConfiguration().caffeineJCacheConfiguration(properties);

        assertThat(configuration.getMaximumSize().orElseThrow()).isEqualTo(20);
        assertThat(configuration.getExpireAfterWrite().orElseThrow())
                .isEqualTo(Duration.ofMinutes(5).toNanos());
        assertThat(configuration.isStatisticsEnabled()).isTrue();
        assertThat(configuration.isManagementEnabled()).isTrue();
    }
}
