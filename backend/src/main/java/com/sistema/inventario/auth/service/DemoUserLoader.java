package com.sistema.inventario.auth.service;

import com.sistema.inventario.auth.domain.User;
import com.sistema.inventario.auth.domain.UserRole;
import com.sistema.inventario.auth.repository.UserRepository;
import com.sistema.inventario.inventory.domain.Category;
import com.sistema.inventario.inventory.domain.Product;
import com.sistema.inventario.inventory.repository.CategoryRepository;
import com.sistema.inventario.inventory.repository.ProductRepository;
import com.sistema.inventario.payroll.domain.Employee;
import com.sistema.inventario.payroll.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("demo")
public class DemoUserLoader {
    @Bean
    CommandLineRunner loadDemoData(UserRepository users, PasswordEncoder passwordEncoder,
                                   CategoryRepository categories, ProductRepository products,
                                   EmployeeRepository employees, Clock clock,
                                   @Value("${app.demo.password:Demo2026*}") String demoPassword) {
        return args -> {
            ensureUser(users, passwordEncoder, "superadmin", UserRole.SUPERADMIN, demoPassword);
            ensureUser(users, passwordEncoder, "compras", UserRole.COMPRAS, demoPassword);
            ensureUser(users, passwordEncoder, "nomina", UserRole.NOMINA, demoPassword);
            loadCategoriesAndProducts(categories, products, clock);
            loadEmployees(employees, clock);
        };
    }

    private void ensureUser(UserRepository users, PasswordEncoder passwordEncoder,
                            String username, UserRole role, String password) {
        if (!users.existsByUsername(username)) {
            users.save(new User(UUID.randomUUID(), username, passwordEncoder.encode(password), role, true));
        }
    }

    private void loadCategoriesAndProducts(CategoryRepository categories, ProductRepository products, Clock clock) {
        Category grains = ensureCategory(categories, "Granos");
        Category dairy = ensureCategory(categories, "Lácteos");
        Category meats = ensureCategory(categories, "Carnes");
        Category vegetables = ensureCategory(categories, "Verduras");
        Category cleaning = ensureCategory(categories, "Aseo");

        var now = clock.instant();
        ensureProduct(products, grains, "GRA-ARROZ", "Arroz", "Arroz blanco, presentación de 1 kg", "4200.00", now);
        ensureProduct(products, grains, "GRA-FRIJOL", "Fríjol", "Fríjol seco, presentación de 1 kg", "7800.00", now);
        ensureProduct(products, grains, "GRA-LENTEJA", "Lenteja", "Lenteja seca, presentación de 1 kg", "5600.00", now);
        ensureProduct(products, dairy, "LAC-LECHE", "Leche", "Leche entera, presentación de 1 litro", "4600.00", now);
        ensureProduct(products, dairy, "LAC-QUESO", "Queso", "Queso campesino, presentación de 500 g", "13500.00", now);
        ensureProduct(products, dairy, "LAC-YOGUR", "Yogur", "Yogur natural, presentación de 1 litro", "8200.00", now);
        ensureProduct(products, meats, "CAR-POLLO", "Pollo", "Pollo fresco, presentación de 1 kg", "11800.00", now);
        ensureProduct(products, meats, "CAR-RES", "Carne de res", "Carne de res para guisar, presentación de 1 kg", "23500.00", now);
        ensureProduct(products, meats, "CAR-CERDO", "Cerdo", "Carne de cerdo, presentación de 1 kg", "19800.00", now);
        ensureProduct(products, vegetables, "VER-TOMATE", "Tomate", "Tomate chonto, presentación de 1 kg", "4800.00", now);
        ensureProduct(products, vegetables, "VER-CEBOLLA", "Cebolla", "Cebolla cabezona, presentación de 1 kg", "3900.00", now);
        ensureProduct(products, vegetables, "VER-PAPA", "Papa", "Papa pastusa, presentación de 1 kg", "3500.00", now);
        ensureProduct(products, cleaning, "ASE-JABON", "Jabón", "Jabón de tocador, unidad", "3200.00", now);
        ensureProduct(products, cleaning, "ASE-DETERGENTE", "Detergente", "Detergente en polvo, presentación de 1 kg", "9700.00", now);
        ensureProduct(products, cleaning, "ASE-DESINFECTANTE", "Desinfectante", "Desinfectante multiusos, presentación de 1 litro", "6800.00", now);
    }

    private Category ensureCategory(CategoryRepository categories, String name) {
        return categories.findByName(name)
                .orElseGet(() -> categories.saveAndFlush(new Category(UUID.randomUUID(), name, true)));
    }

    private void ensureProduct(ProductRepository products, Category category, String sku, String name,
                               String description, String price, java.time.Instant now) {
        if (!products.existsBySku(sku)) {
            products.saveAndFlush(new Product(UUID.randomUUID(), category, sku, name, description,
                    new BigDecimal(price), now));
        }
    }

    private void loadEmployees(EmployeeRepository employees, Clock clock) {
        var now = clock.instant();
        ensureEmployee(employees, "DEMO-EMP-001", "Ana", "Torres", "1500000.00", now);
        ensureEmployee(employees, "DEMO-EMP-002", "Luis", "Gómez", "1750000.00", now);
        ensureEmployee(employees, "DEMO-EMP-003", "Marta", "Ríos", "1900000.00", now);
    }

    private void ensureEmployee(EmployeeRepository employees, String documentNumber, String firstName,
                                String lastName, String salary, java.time.Instant createdAt) {
        if (!employees.existsByDocumentNumber(documentNumber)) {
            employees.saveAndFlush(new Employee(UUID.randomUUID(), documentNumber, firstName, lastName,
                    new BigDecimal(salary), createdAt));
        }
    }
}
