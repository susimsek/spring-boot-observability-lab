package io.github.susimsek.springbootmonitoring.web;

import static org.springframework.http.HttpStatus.NOT_FOUND;

import io.github.susimsek.springbootmonitoring.config.ApplicationProperties;
import io.github.susimsek.springbootmonitoring.dto.CreateOrderRequest;
import io.github.susimsek.springbootmonitoring.dto.OrderResponse;
import io.github.susimsek.springbootmonitoring.messaging.OrderEventPublisher;
import io.github.susimsek.springbootmonitoring.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order persistence and Kafka event publishing")
public class OrderController {

    private final OrderService orderService;
    private final OrderEventPublisher eventPublisher;
    private final ApplicationProperties properties;

    @PostMapping
    @Operation(summary = "Create an order in the embedded H2 database")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse created = orderService.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(created.id())
                        .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "List persisted orders")
    public List<OrderResponse> findAll() {
        return orderService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find an order by id")
    public OrderResponse findOne(@PathVariable long id) {
        return orderService
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Order not found"));
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "Publish an order-created event to Kafka")
    public ResponseEntity<Map<String, String>> publish(@PathVariable long id) {
        OrderResponse order =
                orderService
                        .findById(id)
                        .orElseThrow(
                                () -> new ResponseStatusException(NOT_FOUND, "Order not found"));
        eventPublisher.publish(order);
        return ResponseEntity.accepted()
                .body(
                        Map.of(
                                "status",
                                "queued",
                                "topic",
                                properties.kafka().orderTopic(),
                                "orderId",
                                Long.toString(order.id())));
    }
}
