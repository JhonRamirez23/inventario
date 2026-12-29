package com.sistema.inventario;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sistema.inventario.inventory.domain.Category;
import com.sistema.inventario.inventory.domain.Product;
import com.sistema.inventario.inventory.repository.CategoryRepository;
import com.sistema.inventario.inventory.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ProductConflictIT {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void clean() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void sameVersionSucceedsOnceThenReturnsConflict() throws Exception {
        Category category = categoryRepository.save(new Category(UUID.randomUUID(), "Tecnología", true));
        Product product = productRepository.saveAndFlush(new Product(UUID.randomUUID(), category, "SKU-001", "Teclado",
                "Mecánico", new BigDecimal("100.00"), Instant.now()));

        String body = """
                {"categoryId":"%s","sku":"SKU-001","name":"Teclado actualizado",\n"description":"Mecánico","unitPrice":120.00,"version":0}
                """.formatted(category.getId());

        mockMvc.perform(put("/api/products/{id}", product.getId())
                        .with(user("compras").roles("COMPRAS"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(put("/api/products/{id}", product.getId())
                        .with(user("compras").roles("COMPRAS"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.errors").isArray());
    }
}
