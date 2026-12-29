package com.sistema.inventario.inventory.service;

public class ProductAlreadyExistsException extends RuntimeException {
    public ProductAlreadyExistsException(String sku) {
        super("Ya existe un producto con el SKU " + sku);
    }
}
