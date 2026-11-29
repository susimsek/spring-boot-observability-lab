package io.github.susimsek.springbootmonitoring.repository;

import io.github.susimsek.springbootmonitoring.domain.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {}
