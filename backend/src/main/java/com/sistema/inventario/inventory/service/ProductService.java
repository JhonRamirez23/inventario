package com.sistema.inventario.inventory.service;

import com.sistema.inventario.inventory.domain.Category;
import com.sistema.inventario.inventory.domain.Product;
import com.sistema.inventario.inventory.dto.ProductCreateRequest;
import com.sistema.inventario.inventory.dto.ProductPageResponse;
import com.sistema.inventario.inventory.dto.ProductResponse;
import com.sistema.inventario.inventory.dto.ProductUpdateRequest;
import com.sistema.inventario.inventory.repository.CategoryRepository;
import com.sistema.inventario.inventory.repository.ProductRepository;
import com.sistema.inventario.shared.web.ResourceNotFoundException;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private static final int MAX_PAGE_SIZE = 100;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final Clock clock;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                          Clock clock) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findAll(String query, UUID categoryId, int page, int size, String sort) {
        if (page < 0) {
            throw new IllegalArgumentException("page debe ser mayor o igual a cero");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("size debe estar entre 1 y 100");
        }
        Pageable pageable = PageRequest.of(page, size, parseSort(sort));
        Specification<Product> specification = activeProducts();
        if (categoryId != null) {
            specification = specification.and(categoryEquals(categoryId));
        }
        if (query != null && !query.isBlank()) {
            specification = specification.and(textContains(query));
        }
        Page<Product> products = productRepository.findAll(specification, pageable);
        return new ProductPageResponse(products.getContent().stream().map(this::toResponse).toList(),
                products.getNumber(), products.getSize(), products.getTotalElements(), products.getTotalPages());
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        String sku = request.sku().trim();
        if (productRepository.existsBySku(sku)) {
            throw new ProductAlreadyExistsException(sku);
        }
        Category category = category(request.categoryId());
        Product product = new Product(UUID.randomUUID(), category, sku, request.name().trim(),
                request.description(), request.unitPrice(), clock.instant());
        try {
            return toResponse(productRepository.saveAndFlush(product));
        } catch (DataIntegrityViolationException exception) {
            throw new ProductAlreadyExistsException(sku);
        }
    }

    @Transactional
    public ProductResponse update(UUID id, ProductUpdateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
        if (!product.getVersion().equals(request.version())) {
            throw new ObjectOptimisticLockingFailureException(Product.class, id);
        }
        product.update(category(request.categoryId()), request.sku().trim(), request.name().trim(),
                request.description(), request.unitPrice(), clock.instant());
        return toResponse(productRepository.saveAndFlush(product));
    }

    @Transactional
    public void deactivate(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
        product.deactivate(clock.instant());
    }

    @Transactional
    public Product increaseStock(UUID id, int quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
        if (!product.isActive()) {
            throw new IllegalArgumentException("No se puede comprar un producto inactivo");
        }
        product.increaseStock(quantity, clock.instant());
        return product;
    }

    private Category category(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getCategory().getId(), product.getCategory().getName(),
                product.getSku(), product.getName(), product.getDescription(), product.getUnitPrice(),
                product.getStock(), product.isActive(), product.getVersion());
    }

    private Sort parseSort(String value) {
        String raw = value == null || value.isBlank() ? "name,asc" : value;
        String[] parts = raw.split(",", -1);
        if (parts.length > 2 || !SORT_FIELDS.contains(parts[0])) {
            throw new IllegalArgumentException("sort no es válido");
        }
        Sort.Direction direction = parts.length == 2 ? Sort.Direction.fromOptionalString(parts[1]).orElse(null) : Sort.Direction.ASC;
        if (direction == null) {
            throw new IllegalArgumentException("sort no es válido");
        }
        return Sort.by(direction, parts[0]);
    }

    private Specification<Product> activeProducts() {
        return (root, query, builder) -> builder.isTrue(root.get("active"));
    }

    private Specification<Product> categoryEquals(UUID categoryId) {
        return categoryId == null ? null : (root, query, builder) -> builder.equal(root.get("category").get("id"), categoryId);
    }

    private Specification<Product> textContains(String query) {
        return query == null || query.isBlank() ? null : (root, criteriaQuery, builder) -> {
            String pattern = "%" + query.trim().toLowerCase() + "%";
            return builder.or(builder.like(builder.lower(root.get("sku")), pattern),
                    builder.like(builder.lower(root.get("name")), pattern));
        };
    }

    private static final java.util.Set<String> SORT_FIELDS = java.util.Set.of("sku", "name", "unitPrice", "stock", "createdAt");
}
