package com.example.product.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.product.dto.ApiResponse;
import com.example.product.dto.ProductRequest;
import com.example.product.dto.ProductResponse;
import com.example.product.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

	private final ProductService productService;

	// ─── CREATE ────────────────────────────────────────────────────────────────

	@PostMapping
	public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@Valid @RequestBody ProductRequest request) {
		ProductResponse response = productService.createProduct(request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.success("Product created successfully", response));
	}

	// ─── READ ──────────────────────────────────────────────────────────────────

	@GetMapping
	public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts() {
		List<ProductResponse> products = productService.getAllProducts();
		return ResponseEntity.ok(ApiResponse.success("Products retrieved", products));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
		ProductResponse product = productService.getProductById(id);
		return ResponseEntity.ok(ApiResponse.success("Product retrieved", product));
	}

	@GetMapping("/sku/{sku}")
	public ResponseEntity<ApiResponse<ProductResponse>> getProductBySku(@PathVariable String sku) {
		ProductResponse product = productService.getProductBySku(sku);
		return ResponseEntity.ok(ApiResponse.success("Product retrieved", product));
	}

	@GetMapping("/category/{category}")
	public ResponseEntity<ApiResponse<List<ProductResponse>>> getByCategory(@PathVariable String category) {
		List<ProductResponse> products = productService.getProductsByCategory(category);
		return ResponseEntity.ok(ApiResponse.success("Products retrieved", products));
	}

	@GetMapping("/search")
	public ResponseEntity<ApiResponse<List<ProductResponse>>> searchProducts(@RequestParam String name) {
		List<ProductResponse> products = productService.searchProducts(name);
		return ResponseEntity.ok(ApiResponse.success("Search results", products));
	}

	@GetMapping("/price-range")
	public ResponseEntity<ApiResponse<List<ProductResponse>>> getByPriceRange(@RequestParam BigDecimal min,
			@RequestParam BigDecimal max) {
		List<ProductResponse> products = productService.getProductsByPriceRange(min, max);
		return ResponseEntity.ok(ApiResponse.success("Products in price range", products));
	}

	@GetMapping("/in-stock")
	public ResponseEntity<ApiResponse<List<ProductResponse>>> getInStockProducts() {
		List<ProductResponse> products = productService.getInStockProducts();
		return ResponseEntity.ok(ApiResponse.success("In-stock products", products));
	}

	// ─── UPDATE ────────────────────────────────────────────────────────────────

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(@PathVariable Long id,
			@Valid @RequestBody ProductRequest request) {
		ProductResponse response = productService.updateProduct(id, request);
		return ResponseEntity.ok(ApiResponse.success("Product updated successfully", response));
	}

	@PatchMapping("/{id}/quantity")
	public ResponseEntity<ApiResponse<ProductResponse>> updateQuantity(@PathVariable Long id,
			@RequestParam Integer quantity) {
		ProductResponse response = productService.patchProductQuantity(id, quantity);
		return ResponseEntity.ok(ApiResponse.success("Quantity updated", response));
	}

	// ─── DELETE ────────────────────────────────────────────────────────────────

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
		productService.deleteProduct(id);
		return ResponseEntity.ok(ApiResponse.success("Product deleted successfully", null));
	}
}
