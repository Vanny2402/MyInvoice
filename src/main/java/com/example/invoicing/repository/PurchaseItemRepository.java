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
            SELECT COALESCE(SUM(COALESCE(i.lineTotal, COALESCE(i.price, 0) * COALESCE(i.quantity, 0))), 0)
            FROM PurchaseItem i
            """)
    BigDecimal sumRecordedPurchaseLineTotals();

    @Query("""
            SELECT i.id AS id,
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

    interface ProductPurchaseCostProjection {
        Long getId();
        BigDecimal getQuantity();
        BigDecimal getPrice();
        ZonedDateTime getPurchasedAt();
    }
}
