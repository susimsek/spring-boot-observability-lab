package io.github.susimsek.springbootmonitoring.messaging;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderCreatedConsumer {

    private final ObservationRegistry observationRegistry;
    private final Counter consumedCounter;

    public OrderCreatedConsumer(
            ObservationRegistry observationRegistry, MeterRegistry meterRegistry) {
        this.observationRegistry = observationRegistry;
        this.consumedCounter =
                Counter.builder("app.kafka.orders.consumed")
                        .description("Order events handled by the Kafka consumer")
                        .register(meterRegistry);
    }

    @KafkaListener(topics = "${app.kafka.order-topic:orders.created}")
    public void receive(String event) {
        Observation.createNotStarted("orders.consume", observationRegistry)
                .lowCardinalityKeyValue("messaging.system", "kafka")
                .observe(
                        () -> {
                            consumedCounter.increment();
                            log.info("Order event consumed payload={}", event);
                        });
    }
}
