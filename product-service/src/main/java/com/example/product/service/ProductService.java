package com.example.product.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.product.dto.ProductRequest;
import com.example.product.dto.ProductResponse;
import com.example.product.exception.DuplicateSkuException;
import com.example.product.exception.ProductNotFoundException;
import com.example.product.model.Product;
import com.example.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {

	private final ProductRepository productRepository;

	// ─── CREATE ────────────────────────────────────────────────────────────────

	public ProductResponse createProduct(ProductRequest request) {
		log.info("Creating product with SKU: {}", request.getSku());

		if (productRepository.existsBySku(request.getSku())) {
			throw new DuplicateSkuException(request.getSku());
		}

		Product product = mapToEntity(request);
		Product saved = productRepository.save(product);
		log.info("Product created successfully with id: {}", saved.getId());
		return mapToResponse(saved);
	}

	// ─── READ ──────────────────────────────────────────────────────────────────

	@Transactional(readOnly = true)
	public List<ProductResponse> getAllProducts() {
		log.info("Fetching all products");
		return productRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public ProductResponse getProductById(Long id) {
		log.info("Fetching product with id: {}", id);
		Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
		return mapToResponse(product);
	}

	@Transactional(readOnly = true)
	public ProductResponse getProductBySku(String sku) {
		log.info("Fetching product with SKU: {}", sku);
		Product product = productRepository.findBySku(sku).orElseThrow(() -> new ProductNotFoundException(sku));
		return mapToResponse(product);
	}

	@Transactional(readOnly = true)
	public List<ProductResponse> getProductsByCategory(String category) {
		log.info("Fetching products in category: {}", category);
		return productRepository.findByCategory(category).stream().map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public List<ProductResponse> searchProducts(String name) {
		log.info("Searching products with name: {}", name);
		return productRepository.findByNameContainingIgnoreCase(name).stream().map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public List<ProductResponse> getProductsByPriceRange(BigDecimal min, BigDecimal max) {
		return productRepository.findByPriceRange(min, max).stream().map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public List<ProductResponse> getInStockProducts() {
		return productRepository.findAllInStock().stream().map(this::mapToResponse).collect(Collectors.toList());
	}

	// ─── UPDATE ────────────────────────────────────────────────────────────────

	public ProductResponse updateProduct(Long id, ProductRequest request) {
		log.info("Updating product with id: {}", id);
		Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));

		// Check SKU uniqueness only if changed
		if (!product.getSku().equals(request.getSku()) && productRepository.existsBySku(request.getSku())) {
			throw new DuplicateSkuException(request.getSku());
		}

		product.setName(request.getName());
		product.setDescription(request.getDescription());
		product.setPrice(request.getPrice());
		product.setQuantity(request.getQuantity());
		product.setCategory(request.getCategory());
		product.setSku(request.getSku());

		Product updated = productRepository.save(product);
		log.info("Product updated successfully with id: {}", updated.getId());
		return mapToResponse(updated);
	}

	public ProductResponse patchProductQuantity(Long id, Integer quantity) {
		log.info("Updating quantity for product id: {}", id);
		Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
		product.setQuantity(quantity);
		return mapToResponse(productRepository.save(product));
	}

	// ─── DELETE ────────────────────────────────────────────────────────────────

	public void deleteProduct(Long id) {
		log.info("Deleting product with id: {}", id);
		if (!productRepository.existsById(id)) {
			throw new ProductNotFoundException(id);
		}
		productRepository.deleteById(id);
		log.info("Product deleted successfully with id: {}", id);
	}

	// ─── MAPPERS ───────────────────────────────────────────────────────────────

    private Product mapToEntity(ProductRequest request) {
        return Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .category(request.getCategory())
                .sku(request.getSku())
                .build();
    }

    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .category(product.getCategory())
                .sku(product.getSku())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}