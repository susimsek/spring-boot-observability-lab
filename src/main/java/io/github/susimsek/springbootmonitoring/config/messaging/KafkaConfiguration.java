package io.github.susimsek.springbootmonitoring.config.messaging;

import io.github.susimsek.springbootmonitoring.config.ApplicationProperties;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configures Kafka listeners and the application topic. */
@Configuration(proxyBeanMethods = false)
public class KafkaConfiguration {

    @Bean
    NewTopic ordersCreatedTopic(ApplicationProperties properties) {
        return new NewTopic(properties.kafka().orderTopic(), 1, (short) 1);
    }
}
