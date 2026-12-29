package com.sistema.inventario.purchasing.repository;

import com.sistema.inventario.purchasing.domain.PurchaseItem;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseItemRepository extends JpaRepository<PurchaseItem, UUID> {
}
