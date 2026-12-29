package com.sistema.inventario;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sistema.inventario.inventory.domain.Category;
import com.sistema.inventario.inventory.domain.Product;
import com.sistema.inventario.inventory.repository.CategoryRepository;
import com.sistema.inventario.inventory.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class ProductQueryCountIT {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @BeforeEach
    void clean() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void queryCountDoesNotGrowWithProductCount() throws Exception {
        long oneProductQueries = executeListAndReadQueryCount(1);
        clean();
        long fiftyProductQueries = executeListAndReadQueryCount(50);

        assertEquals(oneProductQueries, fiftyProductQueries);
    }

    private long executeListAndReadQueryCount(int count) throws Exception {
        Instant now = Instant.now();
        for (int index = 0; index < count; index++) {
            Category category = categoryRepository.save(new Category(UUID.randomUUID(), "Categoría " + index, true));
            productRepository.save(new Product(UUID.randomUUID(), category, "SKU-" + index, "Producto " + index,
                    null, new BigDecimal("10.00"), now));
        }
        productRepository.flush();

        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        mockMvc.perform(get("/api/products?page=0&size=100&sort=name,asc")
                        .with(user("compras").roles("COMPRAS"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        return statistics.getPrepareStatementCount();
    }
}
