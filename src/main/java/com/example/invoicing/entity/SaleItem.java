package com.example.invoicing.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Table(
        name = "sale_items",
        indexes = {
                @Index(name = "idx_sale_item_sale_id", columnList = "sale_id"),
                @Index(name = "idx_sale_item_product_id", columnList = "product_id")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonBackReference
    private Sale sale;

    @ManyToOne
    private Product product;

    @Column(precision = 38, scale = 6)
    private BigDecimal qty = BigDecimal.ZERO;
    private BigDecimal price = BigDecimal.ZERO;

    @Column(name = "line_total", precision = 14, scale = 2)
    private BigDecimal lineTotal = BigDecimal.ZERO;

    @PrePersist
    @PreUpdate
    public void computeLineTotal() {
        if (qty == null) qty = BigDecimal.ZERO;
        if (price == null) price = BigDecimal.ZERO;
        this.lineTotal = qty.multiply(price);
    }
}
