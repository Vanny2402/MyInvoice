package com.example.invoicing.dto;

public record ProductInventorySummaryDTO(
        Double totalPurchaseValue,
        Double totalSalesValue,
        Integer productsWithUnpricedStock
) {
}
