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

import com.example.invoicing.entity.Product;
import com.example.invoicing.entity.Purchase;
import com.example.invoicing.entity.PurchaseItem;
import com.example.invoicing.repository.ProductRepository;
import com.example.invoicing.repository.PurchaseItemRepository;
import com.example.invoicing.repository.PurchaseRepository;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceImplTest {

    @Mock
    private PurchaseRepository purchaseRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PurchaseItemRepository purchaseItemRepository;

    @InjectMocks
    private PurchaseServiceImpl service;

    @Test
    void createLoadsEachDistinctProductWithOneRepositoryCall() {
        Product product = Product.builder().id(21L).stock(2).build();
        when(productRepository.findAllById(List.of(21L))).thenReturn(List.of(product));

        PurchaseItem firstItem = purchaseItem(21L);
        PurchaseItem secondItem = purchaseItem(21L);
        Purchase purchase = new Purchase();
        purchase.setItems(List.of(firstItem, secondItem));
        when(purchaseRepository.save(purchase)).thenReturn(purchase);

        service.create(purchase);

        verify(productRepository).findAllById(List.of(21L));
        verify(productRepository, never()).findById(anyLong());
        assertEquals(4, product.getStock());
    }

    private static PurchaseItem purchaseItem(Long productId) {
        PurchaseItem item = new PurchaseItem();
        item.setProduct(Product.builder().id(productId).build());
        item.setQuantity(1);
        item.setPrice(BigDecimal.TEN);
        return item;
    }
}
