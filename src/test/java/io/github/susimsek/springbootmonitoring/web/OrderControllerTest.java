package io.github.susimsek.springbootmonitoring.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.ACCEPTED;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import io.github.susimsek.springbootmonitoring.config.ApplicationProperties;
import io.github.susimsek.springbootmonitoring.dto.OrderResponse;
import io.github.susimsek.springbootmonitoring.messaging.OrderEventPublisher;
import io.github.susimsek.springbootmonitoring.service.OrderService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

class OrderControllerTest {

    private final OrderService orderService = mock(OrderService.class);
    private final OrderEventPublisher eventPublisher = mock(OrderEventPublisher.class);
    private final OrderController controller =
            new OrderController(orderService, eventPublisher, new ApplicationProperties());

    @Test
    void publishQueuesExistingOrderAndReturnsAccepted() {
        OrderResponse order =
                new OrderResponse(
                        17L,
                        "demo-sku",
                        3,
                        new BigDecimal("5.50"),
                        Instant.parse("2026-01-01T00:00:00Z"));
        when(orderService.findById(17L)).thenReturn(Optional.of(order));

        ResponseEntity<Map<String, String>> response = controller.publish(17L);

        assertEquals(ACCEPTED, response.getStatusCode());
        assertEquals(
                Map.of("status", "queued", "topic", "orders.created", "orderId", "17"),
                response.getBody());
        verify(eventPublisher).publish(order);
    }

    @Test
    void publishReturnsNotFoundForUnknownOrder() {
        when(orderService.findById(404L)).thenReturn(Optional.empty());

        ResponseStatusException error =
                assertThrows(ResponseStatusException.class, () -> controller.publish(404L));

        assertEquals(NOT_FOUND, error.getStatusCode());
    }
}
