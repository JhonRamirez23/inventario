package com.sistema.inventario.purchasing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

public record PurchaseItemRequest(
        @NotNull UUID productId,
        @Positive int quantity,
        @NotNull @DecimalMin("0.00") BigDecimal unitPrice) {
}
