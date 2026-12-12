package com.example.invoicing.serviceimpl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.invoicing.dto.ProductListDTO;
import com.example.invoicing.dto.ProductInventorySummaryDTO;
import com.example.invoicing.entity.Product;
import com.example.invoicing.repository.ProductRepository;
import com.example.invoicing.repository.PurchaseItemRepository;
import com.example.invoicing.service.ProductService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

	private final ProductRepository repo;
	private final PurchaseItemRepository purchaseItemRepository;

	@Override
	public List<ProductListDTO> findAll() {
		return repo.findAllListProjection();
	}

	@Override
	public Page<ProductListDTO> findPage(String search, Pageable pageable) {
		return repo.pageAllListProjection(search, pageable);
	}

	@Override
	public ProductInventorySummaryDTO getInventorySummary() {
		return new ProductInventorySummaryDTO(
				purchaseItemRepository.sumRecordedPurchaseLineTotals().doubleValue(),
				repo.sumCurrentStockSalesEstimate());
	}

	@Override
	public ProductListDTO findById(Long id) {
		return repo.findListProjectionById(id)
				.orElseThrow(() -> new RuntimeException("Product not found"));
	}

	@Override
	public Product create(Product product) {
		validateStockScale(product.getStock());
		return repo.save(product);
	}

	@Override
	public Product update(Long id, Product data) {
		validateStockScale(data.getStock());
		Product p = repo.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
	    p.setName(data.getName());
	    p.setPrice(data.getPrice());
	    p.setProductColor(data.getProductColor());
	    p.setProductType(data.getProductType());
	    p.setStock(data.getStock());
	    p.setRemark(data.getRemark());
	    p.setPurchasePrice(data.getPurchasePrice());
		return repo.save(p);
	}

	@Override
	public void delete(Long id) {
		repo.deleteById(id);
	}

	private void validateStockScale(BigDecimal stock) {
		if (stock != null && stock.stripTrailingZeros().scale() > 6) {
			throw new IllegalArgumentException("Stock supports up to 6 decimal places");
		}
	}
}
