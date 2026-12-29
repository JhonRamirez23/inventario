package com.sistema.inventario.purchasing.domain;

import com.sistema.inventario.auth.domain.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "purchases")
public class Purchase {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "purchased_at", nullable = false)
    private Instant purchasedAt;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "purchase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseItem> items = new ArrayList<>();

    protected Purchase() {
    }

    public Purchase(UUID id, Instant now, BigDecimal total) {
        this.id = id;
        this.purchasedAt = now;
        this.total = total;
        this.createdAt = now;
    }

    public void addItem(PurchaseItem item) {
        items.add(item);
        item.assignPurchase(this);
    }

    public UUID getId() { return id; }
    public Instant getPurchasedAt() { return purchasedAt; }
    public BigDecimal getTotal() { return total; }
    public List<PurchaseItem> getItems() { return items; }
}
