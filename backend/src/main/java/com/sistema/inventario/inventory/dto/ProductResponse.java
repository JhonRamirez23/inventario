package com.sistema.inventario.inventory.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(UUID id, UUID categoryId, String categoryName, String sku,
                              String name, String description, BigDecimal unitPrice,
                              int stock, boolean active, Long version) {
}
