package com.example.invoicing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductSaleHistoryDTO(
        Long id,
        Long saleId,
        String productName,
        LocalDateTime saleDate,
        String customerName,
        BigDecimal quantity,
        BigDecimal price,
        BigDecimal priceIn
) {
}
