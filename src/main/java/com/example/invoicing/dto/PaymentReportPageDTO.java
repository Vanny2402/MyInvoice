package com.example.invoicing.dto;

import java.math.BigDecimal;
import java.util.List;

public record PaymentReportPageDTO(
        List<PaymentReportDTO> content,
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last,
        BigDecimal totalAmount
) {
}
