package com.sistema.inventario.purchasing.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PurchaseResponse(UUID id, Instant purchasedAt, BigDecimal total, List<PurchaseItemResponse> items) {
    public record PurchaseItemResponse(UUID productId, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {
    }
}
