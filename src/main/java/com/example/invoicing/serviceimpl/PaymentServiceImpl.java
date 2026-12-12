package com.example.invoicing.serviceimpl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.invoicing.dto.PaymentDTO;
import com.example.invoicing.dto.PaymentReportPageDTO;
import com.example.invoicing.dto.PaymentReportDTO;
import com.example.invoicing.entity.Customer;
import com.example.invoicing.entity.Payment;
import com.example.invoicing.repository.PaymentRepository;
import com.example.invoicing.service.CustomerService;
import com.example.invoicing.service.PaymentService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository repo;
    private final CustomerService customerService;
       
    @Override
    public List<Payment> findAll() {
        return repo.findAll();
    }

    @Override
    public Payment findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    @Override
    public Payment create(Payment payment) {
        Customer customer = payment.getCustomer();
        if (customer != null) {
            customerService.decreaseDebt(customer.getId(), payment.getAmount());
        }
        return repo.save(payment);
    }

    @Override
    public Payment update(Long id, Payment data) {
        Payment existing = findById(id);
        Customer customer = existing.getCustomer();

        if (customer != null) {
            customerService.increaseDebt(customer.getId(), existing.getAmount()); // restore old
            customerService.decreaseDebt(customer.getId(), data.getAmount());     // apply new
        }

        existing.setAmount(data.getAmount());
        existing.setRemark(data.getRemark());
        existing.setPaymentDate(data.getPaymentDate());
        return repo.save(existing);
    }

    @Override
    public void delete(Long id) {
        Payment existing = findById(id);
        Customer customer = existing.getCustomer();

        if (customer != null) {
            customerService.increaseDebt(customer.getId(), existing.getAmount());
        }

        repo.delete(existing);
    }

    @Override
    public List<Payment> findByCustomer(Customer customer) {
        return repo.findByCustomer(customer);
    }

    @Override
    public List<PaymentDTO> findByCustomerId(Long customerId) {
        List<Payment> payments = repo.findByCustomerId(customerId);

        return payments.stream().map(this::toPaymentDTO).collect(Collectors.toList());
    }

    @Override
    public Page<PaymentDTO> findPaymentHistoryByCustomerId(Long customerId, Pageable pageable) {
        return repo.findByCustomerId(customerId, pageable).map(this::toPaymentDTO);
    }

    @Override
    public PaymentReportPageDTO getPaymentReportPage(
            LocalDateTime start,
            LocalDateTime end,
            String search,
            boolean matchPaymentId,
            long paymentId,
            Pageable pageable) {
        Page<PaymentReportDTO> page = repo.findPaymentReportsByRange(
                start, end, search, matchPaymentId, paymentId, pageable);
        return new PaymentReportPageDTO(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast(),
                repo.sumPaymentReportsByRange(start, end, search, matchPaymentId, paymentId));
    }

    private PaymentDTO toPaymentDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setId(payment.getId());

        PaymentDTO.CustomerDTO customerDTO = new PaymentDTO.CustomerDTO();
        customerDTO.setId(payment.getCustomer().getId());
        dto.setCustomer(customerDTO);

        dto.setAmount(payment.getAmount());
        dto.setRemark(payment.getRemark());
        dto.setPaymentDate(payment.getPaymentDate());
        return dto;
    }
    
    @Override
    public List<PaymentReportDTO> getAllPaymentForReport() {
        return repo.findAllPaymentReport();
    }

}



