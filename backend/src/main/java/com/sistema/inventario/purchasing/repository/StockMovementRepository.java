package com.sistema.inventario.purchasing.repository;

import com.sistema.inventario.purchasing.domain.StockMovement;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {
}
