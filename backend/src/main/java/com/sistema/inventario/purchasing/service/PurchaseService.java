package com.sistema.inventario.purchasing.service;

import com.sistema.inventario.inventory.domain.Product;
import com.sistema.inventario.inventory.service.ProductService;
import com.sistema.inventario.purchasing.domain.Purchase;
import com.sistema.inventario.purchasing.domain.PurchaseItem;
import com.sistema.inventario.purchasing.domain.StockMovement;
import com.sistema.inventario.purchasing.dto.PurchaseCreateRequest;
import com.sistema.inventario.purchasing.dto.PurchaseItemRequest;
import com.sistema.inventario.purchasing.dto.PurchaseResponse;
import com.sistema.inventario.purchasing.repository.PurchaseRepository;
import com.sistema.inventario.purchasing.repository.StockMovementRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PurchaseService {
    private final PurchaseRepository purchaseRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductService productService;
    private final Clock clock;

    public PurchaseService(PurchaseRepository purchaseRepository, StockMovementRepository stockMovementRepository,
                           ProductService productService, Clock clock) {
        this.purchaseRepository = purchaseRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.productService = productService;
        this.clock = clock;
    }

    @Transactional
    public PurchaseResponse register(PurchaseCreateRequest request) {
        Instant now = clock.instant();
        Purchase purchase = new Purchase(UUID.randomUUID(), now, total(request));
        for (PurchaseItemRequest itemRequest : request.items()) {
            Product product = productService.increaseStock(itemRequest.productId(), itemRequest.quantity());
            purchase.addItem(new PurchaseItem(UUID.randomUUID(), product, itemRequest.quantity(), itemRequest.unitPrice()));
        }
        purchaseRepository.saveAndFlush(purchase);
        for (PurchaseItem item : purchase.getItems()) {
            stockMovementRepository.saveAndFlush(new StockMovement(UUID.randomUUID(), item.getProduct(), purchase,
                    item.getQuantity(), now));
        }
        return toResponse(purchase);
    }

    private BigDecimal total(PurchaseCreateRequest request) {
        return request.items().stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private PurchaseResponse toResponse(Purchase purchase) {
        return new PurchaseResponse(purchase.getId(), purchase.getPurchasedAt(), purchase.getTotal(),
                purchase.getItems().stream().map(item -> new PurchaseResponse.PurchaseItemResponse(
                        item.getProduct().getId(), item.getQuantity(),
                        item.getUnitPrice(), item.getSubtotal())).toList());
    }
}
