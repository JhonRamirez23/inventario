package com.sistema.inventario;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sistema.inventario.inventory.domain.Category;
import com.sistema.inventario.inventory.domain.Product;
import com.sistema.inventario.inventory.repository.CategoryRepository;
import com.sistema.inventario.inventory.repository.ProductRepository;
import com.sistema.inventario.purchasing.domain.StockMovement;
import com.sistema.inventario.purchasing.repository.PurchaseItemRepository;
import com.sistema.inventario.purchasing.repository.PurchaseRepository;
import com.sistema.inventario.purchasing.repository.StockMovementRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PurchaseRollbackIT {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private PurchaseItemRepository purchaseItemRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @MockitoSpyBean
    private StockMovementRepository stockMovementRepositorySpy;

    @BeforeEach
    void clean() {
        stockMovementRepository.deleteAll();
        purchaseItemRepository.deleteAll();
        purchaseRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void validPurchaseUpdatesStockAndCreatesMovement() throws Exception {
        Product product = product("SKU-001", "Teclado");

        mockMvc.perform(post("/api/purchases")
                        .with(user("compras").roles("COMPRAS"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(product.getId(), 3)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(300.00))
                .andExpect(jsonPath("$.items[0].quantity").value(3));

        Product updated = productRepository.findById(product.getId()).orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(3, updated.getStock());
        org.junit.jupiter.api.Assertions.assertEquals(1, purchaseRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(1, purchaseItemRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(1, stockMovementRepository.count());
    }

    @Test
    void secondMovementFailureRollsBackPurchaseItemsMovementsAndStock() throws Exception {
        Product first = product("SKU-001", "Teclado");
        Product second = product("SKU-002", "Mouse");
        AtomicInteger saves = new AtomicInteger();
        doAnswer(invocation -> {
            if (saves.incrementAndGet() == 2) {
                throw new IllegalStateException("fallo simulado");
            }
            return invocation.callRealMethod();
        }).when(stockMovementRepositorySpy).saveAndFlush(any(StockMovement.class));

        mockMvc.perform(post("/api/purchases")
                        .with(user("compras").roles("COMPRAS"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items":[
                                  {"productId":"%s","quantity":2,"unitPrice":100.00},
                                  {"productId":"%s","quantity":4,"unitPrice":25.00}
                                ]}
                                """.formatted(first.getId(), second.getId())))
                .andExpect(status().isInternalServerError());

        org.junit.jupiter.api.Assertions.assertEquals(0, purchaseRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(0, purchaseItemRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(0, stockMovementRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(0, productRepository.findById(first.getId()).orElseThrow().getStock());
        org.junit.jupiter.api.Assertions.assertEquals(0, productRepository.findById(second.getId()).orElseThrow().getStock());
    }

    private Product product(String sku, String name) {
        Category category = categoryRepository.save(new Category(UUID.randomUUID(), "Tecnología-" + sku, true));
        return productRepository.saveAndFlush(new Product(UUID.randomUUID(), category, sku, name,
                null, new BigDecimal("100.00"), Instant.now()));
    }

    private String body(UUID productId, int quantity) {
        return "{\"items\":[{\"productId\":\"%s\",\"quantity\":%d,\"unitPrice\":100.00}]}"
                .formatted(productId, quantity);
    }
}
