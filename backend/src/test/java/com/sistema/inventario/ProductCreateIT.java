package com.sistema.inventario;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sistema.inventario.inventory.domain.Category;
import com.sistema.inventario.inventory.repository.CategoryRepository;
import com.sistema.inventario.inventory.repository.ProductRepository;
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
class ProductCreateIT {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ProductRepository products;
    @Autowired
    private CategoryRepository categories;

    @BeforeEach
    void clean() {
        products.deleteAll();
        categories.deleteAll();
    }

    @Test
    void superadminAndComprasCanCreateProducts() throws Exception {
        Category category = categories.saveAndFlush(new Category(UUID.randomUUID(), "Alimentos", true));
        mockMvc.perform(post("/api/productos").with(user("admin").roles("SUPERADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(category.getId(), "SKU-ADMIN", "Producto admin", "1200.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value("SKU-ADMIN"))
                .andExpect(jsonPath("$.categoryName").value("Alimentos"))
                .andExpect(jsonPath("$.stock").value(0));

        mockMvc.perform(post("/api/productos").with(user("compras").roles("COMPRAS"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(category.getId(), "SKU-COMPRAS", "Producto compras", "2500.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value("SKU-COMPRAS"));
    }

    @Test
    void nominaCannotCreateProducts() throws Exception {
        mockMvc.perform(post("/api/productos").with(user("nomina").roles("NOMINA"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(UUID.randomUUID(), "SKU-NOMINA", "Producto bloqueado", "1200.00")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void invalidProductReturnsFieldErrors() throws Exception {
        Category category = categories.saveAndFlush(new Category(UUID.randomUUID(), "Alimentos", true));
        mockMvc.perform(post("/api/productos").with(user("compras").roles("COMPRAS"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(category.getId(), "", "", "-1.00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(org.hamcrest.Matchers.greaterThan(0)));
    }

    @Test
    void duplicateSkuReturnsConflictWithClearMessage() throws Exception {
        Category category = categories.saveAndFlush(new Category(UUID.randomUUID(), "Alimentos", true));
        String body = request(category.getId(), "SKU-DUPLICADO", "Arroz", "4200.00");
        mockMvc.perform(post("/api/productos").with(user("compras").roles("COMPRAS"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/productos").with(user("compras").roles("COMPRAS"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe un producto con el SKU SKU-DUPLICADO"));
    }

    private String request(UUID categoryId, String sku, String name, String price) {
        return "{\"categoryId\":\"%s\",\"sku\":\"%s\",\"name\":\"%s\",\"description\":\"Producto de prueba\",\"unitPrice\":%s}"
                .formatted(categoryId, sku, name, price);
    }
}
