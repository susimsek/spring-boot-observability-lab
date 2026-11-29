package io.github.susimsek.springbootmonitoring.config.cache;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.benmanes.caffeine.jcache.spi.CaffeineCachingProvider;
import java.util.HashMap;
import java.util.Map;
import javax.cache.CacheManager;
import javax.cache.Caching;
import org.hibernate.cache.jcache.ConfigSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;

class HibernateCacheConfigurationTest {

    @AfterEach
    void closeCaffeineJCacheProvider() {
        Caching.getCachingProvider(CaffeineCachingProvider.class.getName()).close();
    }

    @Test
    void sharesBootManagedJCacheManagerWithHibernate() {
        CacheManager cacheManager =
                Caching.getCachingProvider(CaffeineCachingProvider.class.getName())
                        .getCacheManager();
        HibernateCacheConfiguration configuration = new HibernateCacheConfiguration();
        HibernatePropertiesCustomizer customizer =
                configuration.hibernateJCacheManagerCustomizer(cacheManager);
        Map<String, Object> hibernateProperties = new HashMap<>();

        customizer.customize(hibernateProperties);

        assertThat(hibernateProperties).containsEntry(ConfigSettings.CACHE_MANAGER, cacheManager);
    }
}
