package io.github.susimsek.springbootmonitoring.dto;

import io.github.susimsek.springbootmonitoring.domain.PurchaseOrder;
import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
        Long id, String sku, int quantity, BigDecimal unitPrice, Instant createdAt) {

    public static OrderResponse from(PurchaseOrder order) {
        return new OrderResponse(
                order.getId(),
                order.getSku(),
                order.getQuantity(),
                order.getUnitPrice(),
                order.getCreatedAt());
    }
}
