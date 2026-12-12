package com.example.invoicing.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.example.invoicing.dto.SaleDTO;
import com.example.invoicing.entity.Customer;
import com.example.invoicing.entity.Product;
import com.example.invoicing.entity.Sale;
import com.example.invoicing.entity.SaleItem;
import com.example.invoicing.repository.PaymentRepository;
import com.example.invoicing.repository.ProductRepository;
import com.example.invoicing.repository.SaleRepository;
import com.example.invoicing.service.CustomerService;

@ExtendWith(MockitoExtension.class)
class SaleServiceImplTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private SaleServiceImpl service;

    @Test
    void createLoadsEachDistinctProductWithOneRepositoryCall() {
        Product product = Product.builder()
                .id(12L)
                .stock(new BigDecimal("0.5"))
                .build();
        when(productRepository.findAllById(List.of(12L))).thenReturn(List.of(product));

        Customer customer = new Customer();
        customer.setId(3L);

        SaleItem firstItem = saleItem(12L);
        SaleItem secondItem = saleItem(12L);
        firstItem.setQty(new BigDecimal("0.1"));
        secondItem.setQty(new BigDecimal("0.15"));
        Sale sale = new Sale();
        sale.setCustomer(customer);
        sale.setItems(List.of(firstItem, secondItem));
        sale.setPaidAmount(BigDecimal.ZERO);
        when(saleRepository.save(sale)).thenReturn(sale);

        service.create(sale);

        verify(productRepository).findAllById(List.of(12L));
        verify(productRepository, never()).findById(anyLong());
        assertEquals(0, product.getStock().compareTo(new BigDecimal("0.25")));
    }

    @Test
    void dateRangeReturnsDtosWithSaleAndProductNames() {
        Customer customer = new Customer();
        customer.setId(3L);
        customer.setName("Test customer");

        Product product = Product.builder().id(12L).name("Test product").build();
        SaleItem item = saleItem(12L);
        item.setProduct(product);

        Sale sale = new Sale();
        sale.setId(7L);
        sale.setCustomer(customer);
        sale.setItems(List.of(item));
        sale.setTotalPrice(BigDecimal.TEN);

        Pageable pageable = PageRequest.of(0, 15);
        when(saleRepository.findByDateRange(any(), any(), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(sale), pageable, 1));

        Page<SaleDTO> result = service.getSalesByDateRange(
                LocalDate.of(2026, 12, 11),
                LocalDate.of(2026, 12, 11),
                pageable);

        assertEquals(7L, result.getContent().get(0).getId());
        assertEquals("Test customer",
                result.getContent().get(0).getCustomer().getName());
        assertEquals("Test product",
                result.getContent().get(0).getItems().get(0).getProductName());
    }

    @Test
    void deletingSaleRestoresFractionalStock() {
        Product product = Product.builder()
                .id(12L)
                .stock(new BigDecimal("0.15"))
                .build();
        Customer customer = new Customer();
        customer.setId(3L);

        SaleItem item = saleItem(12L);
        item.setQty(new BigDecimal("0.1"));
        item.setProduct(product);
        Sale sale = new Sale();
        sale.setId(7L);
        sale.setCustomer(customer);
        sale.setItems(List.of(item));
        sale.setTotalPrice(BigDecimal.ONE);
        sale.setPaidAmount(BigDecimal.ZERO);

        when(saleRepository.findById(7L)).thenReturn(Optional.of(sale));
        when(paymentRepository.findBySale_Id(7L)).thenReturn(List.of());

        service.delete(7L);

        assertEquals(0, product.getStock().compareTo(new BigDecimal("0.25")));
        verify(saleRepository).delete(sale);
    }

    private static SaleItem saleItem(Long productId) {
        SaleItem item = new SaleItem();
        item.setProduct(Product.builder().id(productId).build());
        item.setQty(BigDecimal.ONE);
        item.setPrice(BigDecimal.TEN);
        return item;
    }
}
