package com.sistema.inventario.inventory.repository;

import com.sistema.inventario.inventory.domain.Product;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {
    boolean existsBySku(String sku);
    @EntityGraph(attributePaths = "category")
    Optional<Product> findBySku(String sku);

    @Override
    @EntityGraph(attributePaths = "category")
    Page<Product> findAll(org.springframework.data.jpa.domain.Specification<Product> specification,
                          org.springframework.data.domain.Pageable pageable);
}
