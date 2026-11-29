package io.github.susimsek.springbootmonitoring.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.susimsek.springbootmonitoring.domain.PurchaseOrder;
import io.github.susimsek.springbootmonitoring.dto.CreateOrderRequest;
import io.github.susimsek.springbootmonitoring.repository.PurchaseOrderRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.micrometer.observation.ObservationRegistry;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class OrderServiceTest {

    private final PurchaseOrderRepository repository = Mockito.mock(PurchaseOrderRepository.class);
    private final SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();
    private final OrderService service =
            new OrderService(repository, ObservationRegistry.create(), meterRegistry);

    @Test
    void createPersistsOrderAndRecordsCustomMetrics() {
        CreateOrderRequest request =
                new CreateOrderRequest("observability-demo", 2, new BigDecimal("21.25"));
        when(repository.save(any(PurchaseOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.create(request);

        assertEquals("observability-demo", response.sku());
        assertEquals(2, response.quantity());
        assertEquals(new BigDecimal("21.25"), response.unitPrice());
        verify(repository).save(any(PurchaseOrder.class));
        assertEquals(1.0, meterRegistry.get("app.orders.created").counter().count());
        assertEquals(1, meterRegistry.get("app.orders.create").timer().count());
    }
}
