package com.sistema.inventario.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

public record ProductUpdateRequest(
        @NotNull UUID categoryId,
        @NotBlank @Size(max = 80) String sku,
        @NotBlank @Size(max = 180) String name,
        @Size(max = 500) String description,
        @NotNull @DecimalMin("0.00") BigDecimal unitPrice,
        @NotNull Long version) {
}
