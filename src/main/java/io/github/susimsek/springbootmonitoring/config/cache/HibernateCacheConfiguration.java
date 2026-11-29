package io.github.susimsek.springbootmonitoring.config.cache;

import javax.cache.CacheManager;
import org.hibernate.cache.jcache.ConfigSettings;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configures Hibernate second-level cache regions with bounded Caffeine/JCache storage. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(
        name = "spring.jpa.properties.hibernate.cache.use_second_level_cache",
        havingValue = "true")
public class HibernateCacheConfiguration {

    @Bean
    HibernatePropertiesCustomizer hibernateJCacheManagerCustomizer(
            CacheManager cacheManager) {
        return properties -> properties.put(ConfigSettings.CACHE_MANAGER, cacheManager);
    }
}
