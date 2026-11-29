package io.github.susimsek.springbootmonitoring.messaging;

import io.github.susimsek.springbootmonitoring.config.ApplicationProperties;
import io.github.susimsek.springbootmonitoring.dto.OrderResponse;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObservationRegistry observationRegistry;
    private final MeterRegistry meterRegistry;
    private final String topic;
    private final Counter publishedCounter;
    private final Counter failedCounter;
    private final Timer acknowledgementTimer;

    public OrderEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObservationRegistry observationRegistry,
            MeterRegistry meterRegistry,
            ApplicationProperties properties) {
        this.kafkaTemplate = kafkaTemplate;
        this.observationRegistry = observationRegistry;
        this.meterRegistry = meterRegistry;
        this.topic = properties.kafka().orderTopic();
        this.publishedCounter =
                Counter.builder("app.kafka.orders.published")
                        .description("Order events acknowledged by Kafka")
                        .register(meterRegistry);
        this.failedCounter =
                Counter.builder("app.kafka.orders.publish.failed")
                        .description("Order event sends that failed")
                        .register(meterRegistry);
        this.acknowledgementTimer =
                Timer.builder("app.kafka.publish.acknowledgement")
                        .description("Time between Kafka send and broker acknowledgement")
                        .register(meterRegistry);
    }

    public void publish(OrderResponse order) {
        String payload =
                String.join(
                        "|",
                        Long.toString(order.id()),
                        order.sku(),
                        Integer.toString(order.quantity()),
                        Long.toString(order.createdAt().toEpochMilli()));

        Observation.createNotStarted("orders.publish", observationRegistry)
                .lowCardinalityKeyValue("messaging.system", "kafka")
                .lowCardinalityKeyValue("messaging.destination", topic)
                .highCardinalityKeyValue("order.id", Long.toString(order.id()))
                .observe(
                        () -> {
                            Timer.Sample sample = Timer.start(meterRegistry);
                            kafkaTemplate
                                    .send(topic, Long.toString(order.id()), payload)
                                    .whenComplete(
                                            (result, failure) -> {
                                                sample.stop(acknowledgementTimer);
                                                if (failure == null) {
                                                    publishedCounter.increment();
                                                    log.info(
                                                            "Order event sent topic={} partition={}"
                                                                    + " offset={}",
                                                            topic,
                                                            result.getRecordMetadata().partition(),
                                                            result.getRecordMetadata().offset());
                                                } else {
                                                    failedCounter.increment();
                                                    log.error(
                                                            "Order event send failed for order {}",
                                                            order.id(),
                                                            failure);
                                                }
                                            });
                        });
    }
}
