package com.sistema.inventario;

import static org.assertj.core.api.Assertions.assertThat;

import com.sistema.inventario.inventory.repository.CategoryRepository;
import com.sistema.inventario.inventory.repository.ProductRepository;
import com.sistema.inventario.payroll.domain.Employee;
import com.sistema.inventario.payroll.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest(properties = {"spring.profiles.active=demo", "app.demo.password=Demo2026*"})
@Import(TestcontainersConfiguration.class)
class DemoDataIT {
    @Autowired
    private CategoryRepository categories;
    @Autowired
    private ProductRepository products;
    @Autowired
    private EmployeeRepository employees;
    @Autowired
    @Qualifier("loadDemoData")
    private CommandLineRunner demoDataLoader;

    @Test
    void demoProfileLoadsFiveCategoriesFifteenProductsAndThreeEmployees() {
        assertThat(categories.count()).isEqualTo(5);
        assertThat(products.count()).isEqualTo(15);
        assertThat(employees.count()).isEqualTo(3);
        assertThat(products.findBySku("GRA-ARROZ").orElseThrow().getCategory().getName()).isEqualTo("Granos");
        assertThat(products.findBySku("ASE-DESINFECTANTE").orElseThrow().getCategory().getName()).isEqualTo("Aseo");
    }

    @Test
    void rerunningLoaderDoesNotDuplicateOrOverwriteExistingRecords() throws Exception {
        var seededProduct = products.findBySku("GRA-ARROZ").orElseThrow();
        seededProduct.update(seededProduct.getCategory(), seededProduct.getSku(), "Arroz editado",
                seededProduct.getDescription(), seededProduct.getUnitPrice(), Instant.now());
        products.saveAndFlush(seededProduct);

        var seededEmployee = employees.findAll().stream()
                .filter(employee -> employee.getDocumentNumber().equals("DEMO-EMP-001"))
                .findFirst().orElseThrow();
        employees.delete(seededEmployee);
        employees.saveAndFlush(new Employee(UUID.randomUUID(), "DEMO-EMP-001", "Nombre", "Personalizado",
                new BigDecimal("2100000.00"), Instant.now()));

        demoDataLoader.run();

        assertThat(categories.count()).isEqualTo(5);
        assertThat(products.count()).isEqualTo(15);
        assertThat(employees.count()).isEqualTo(3);
        assertThat(products.findBySku("GRA-ARROZ").orElseThrow().getName()).isEqualTo("Arroz editado");
        assertThat(employees.findAll().stream().filter(employee -> employee.getDocumentNumber().equals("DEMO-EMP-001"))
                .findFirst().orElseThrow().getFirstName()).isEqualTo("Nombre");
    }
}
