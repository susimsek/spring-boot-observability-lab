package io.github.susimsek.springbootmonitoring.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.susimsek.springbootmonitoring.config.ApplicationProperties;
import io.github.susimsek.springbootmonitoring.dto.OrderResponse;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.micrometer.observation.ObservationRegistry;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

class OrderEventPublisherTest {

    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);

    private final SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();

    @Test
    void failedSendRecordsFailureMetricAndAcknowledgementLatency() {
        String topic = "orders.created";
        String payload = "17|demo-sku|3|1767225600000";
        when(kafkaTemplate.send(eq(topic), eq("17"), eq(payload)))
                .thenReturn(
                        CompletableFuture.failedFuture(
                                new IllegalStateException("broker unavailable")));
        OrderEventPublisher publisher =
                new OrderEventPublisher(
                        kafkaTemplate,
                        ObservationRegistry.create(),
                        meterRegistry,
                        new ApplicationProperties());
        OrderResponse order =
                new OrderResponse(
                        17L,
                        "demo-sku",
                        3,
                        new BigDecimal("5.50"),
                        Instant.parse("2026-01-01T00:00:00Z"));

        publisher.publish(order);

        verify(kafkaTemplate).send(topic, "17", payload);
        assertEquals(1.0, meterRegistry.get("app.kafka.orders.publish.failed").counter().count());
        assertEquals(1, meterRegistry.get("app.kafka.publish.acknowledgement").timer().count());
    }
}
