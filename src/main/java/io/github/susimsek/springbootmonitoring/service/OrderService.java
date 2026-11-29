package io.github.susimsek.springbootmonitoring.service;

import io.github.susimsek.springbootmonitoring.domain.PurchaseOrder;
import io.github.susimsek.springbootmonitoring.dto.CreateOrderRequest;
import io.github.susimsek.springbootmonitoring.dto.OrderResponse;
import io.github.susimsek.springbootmonitoring.repository.PurchaseOrderRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final PurchaseOrderRepository repository;
    private final ObservationRegistry observationRegistry;
    private final Counter createdCounter;
    private final Timer createTimer;

    public OrderService(
            PurchaseOrderRepository repository,
            ObservationRegistry observationRegistry,
            MeterRegistry meterRegistry) {
        this.repository = repository;
        this.observationRegistry = observationRegistry;
        this.createdCounter =
                Counter.builder("app.orders.created")
                        .description("Number of orders accepted by the API")
                        .register(meterRegistry);
        this.createTimer =
                Timer.builder("app.orders.create")
                        .description("Time spent validating and persisting an order")
                        .register(meterRegistry);
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        return Observation.createNotStarted("orders.create", observationRegistry)
                .lowCardinalityKeyValue("order.type", "standard")
                .observe(() -> createObserved(request));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return repository.findAll().stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Optional<OrderResponse> findById(long id) {
        return repository.findById(id).map(OrderResponse::from);
    }

    private OrderResponse createObserved(CreateOrderRequest request) {
        return createTimer.record(
                () -> {
                    PurchaseOrder order =
                            repository.save(
                                    new PurchaseOrder(
                                            null,
                                            request.sku(),
                                            request.quantity(),
                                            request.unitPrice()));
                    createdCounter.increment();
                    return OrderResponse.from(order);
                });
    }
}
