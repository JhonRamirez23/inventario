package com.sistema.inventario.purchasing.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record PurchaseCreateRequest(
        @NotEmpty List<@Valid PurchaseItemRequest> items) {
}
