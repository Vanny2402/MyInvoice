package com.example.invoicing.controller;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.invoicing.dto.PaymentDTO;
import com.example.invoicing.dto.PaymentReportPageDTO;
import com.example.invoicing.dto.PaymentReportDTO;
import com.example.invoicing.entity.Payment;
import com.example.invoicing.service.PaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;


    // ✅ Get all payments
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentService.findAll());
    }

    // ✅ Get payment by ID
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.findById(id));
    }

    @GetMapping("/customer/{id}")
    public List<PaymentDTO> getByCustomer(@PathVariable Long id) {
        return paymentService.findByCustomerId(id);
    }
    // ✅ Create new payment
    @PostMapping
    public ResponseEntity<Payment> createPayment(@RequestBody Payment payment) {
        return ResponseEntity.ok(paymentService.create(payment));
    }

    // ✅ Update existing payment
    @PutMapping("/{id}")
    public ResponseEntity<Payment> updatePayment(@PathVariable Long id, @RequestBody Payment payment) {
        return ResponseEntity.ok(paymentService.update(id, payment));
    }

    // ✅ Delete payment
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long id) {
        paymentService.delete(id);
        return ResponseEntity.noContent().build();
    }
    
    
    @GetMapping("/reports")
    public ResponseEntity<List<PaymentReportDTO>> getAllPaymentForReport() {
        return ResponseEntity.ok(paymentService.getAllPaymentForReport());
    }

    @GetMapping("/reports/paged")
    public ResponseEntity<PaymentReportPageDTO> getPaymentReportPage(
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        YearMonth selectedMonth = YearMonth.of(year, month);
        LocalDateTime start = selectedMonth.atDay(1).atStartOfDay();
        LocalDateTime end = selectedMonth.plusMonths(1).atDay(1).atStartOfDay();
        String normalizedSearch = search.trim().toLowerCase();
        boolean matchPaymentId = normalizedSearch.matches("\\d{1,18}");
        long paymentId = matchPaymentId ? Long.parseLong(normalizedSearch) : -1L;
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Order.desc("paymentDate"), Sort.Order.desc("id")));
        return ResponseEntity.ok(paymentService.getPaymentReportPage(
                start,
                end,
                normalizedSearch,
                matchPaymentId,
                paymentId,
                pageable));
    }
}
