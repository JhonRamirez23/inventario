package com.sistema.inventario.purchasing.repository;

import com.sistema.inventario.purchasing.domain.Purchase;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRepository extends JpaRepository<Purchase, UUID> {
}
