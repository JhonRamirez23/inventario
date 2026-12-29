package com.sistema.inventario.purchasing.web;

import com.sistema.inventario.purchasing.dto.PurchaseCreateRequest;
import com.sistema.inventario.purchasing.dto.PurchaseResponse;
import com.sistema.inventario.purchasing.service.PurchaseService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {
    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPERADMIN', 'COMPRAS')")
    public ResponseEntity<PurchaseResponse> register(@Valid @RequestBody PurchaseCreateRequest request) {
        PurchaseResponse response = purchaseService.register(request);
        return ResponseEntity.created(URI.create("/api/purchases/" + response.id())).body(response);
    }
}
