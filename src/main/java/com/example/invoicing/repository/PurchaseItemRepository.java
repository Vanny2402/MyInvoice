package com.example.invoicing.repository;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

import com.example.invoicing.entity.PurchaseItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PurchaseItemRepository extends JpaRepository <PurchaseItem, Long> {

    Page<PurchaseItem> findByPurchaseId(Long purchaseId, Pageable pageable);

    @Query("""
            SELECT i.id AS id,
                   i.product.id AS productId,
                   i.quantity AS quantity,
                   i.price AS price,
                   p.createdAt AS purchasedAt
            FROM PurchaseItem i
            JOIN i.purchase p
            WHERE i.product.id = :productId
            ORDER BY p.createdAt ASC, i.id ASC
            """)
    List<ProductPurchaseCostProjection> findProductPurchaseCosts(
            @Param("productId") Long productId);

    @Query("""
            SELECT i.id AS id,
                   i.product.id AS productId,
                   i.quantity AS quantity,
                   i.price AS price,
                   p.createdAt AS purchasedAt
            FROM PurchaseItem i
            JOIN i.purchase p
            ORDER BY i.product.id ASC, p.createdAt ASC, i.id ASC
            """)
    List<ProductPurchaseCostProjection> findAllProductPurchaseCosts();

    interface ProductPurchaseCostProjection {
        Long getId();
        Long getProductId();
        BigDecimal getQuantity();
        BigDecimal getPrice();
        ZonedDateTime getPurchasedAt();
    }
}
