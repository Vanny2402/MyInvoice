package com.example.invoicing.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
        Product product = Product.builder().id(12L).stock(5).build();
        when(productRepository.findAllById(List.of(12L))).thenReturn(List.of(product));

        Customer customer = new Customer();
        customer.setId(3L);

        SaleItem firstItem = saleItem(12L);
        SaleItem secondItem = saleItem(12L);
        Sale sale = new Sale();
        sale.setCustomer(customer);
        sale.setItems(List.of(firstItem, secondItem));
        sale.setPaidAmount(BigDecimal.ZERO);
        when(saleRepository.save(sale)).thenReturn(sale);

        service.create(sale);

        verify(productRepository).findAllById(List.of(12L));
        verify(productRepository, never()).findById(anyLong());
        assertEquals(3, product.getStock());
    }

    private static SaleItem saleItem(Long productId) {
        SaleItem item = new SaleItem();
        item.setProduct(Product.builder().id(productId).build());
        item.setQty(BigDecimal.ONE);
        item.setPrice(BigDecimal.TEN);
        return item;
    }
}
