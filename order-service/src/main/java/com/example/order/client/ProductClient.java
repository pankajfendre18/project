package com.example.order.client;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@FeignClient(name = "product-service", fallback = ProductClientFallback.class)
public interface ProductClient {

	@GetMapping("/api/products/{id}")
	ProductClientResponse getProductById(@PathVariable Long id);

	@PatchMapping("/api/products/{id}/quantity")
	ProductClientResponse updateQuantity(@PathVariable Long id, @RequestParam Integer quantity);

    // ─── Inner DTO ─────────────────────────────────────────────────────────────
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    class ApiWrapper {
        private boolean success;
        private String message;
        private ProductClientResponse data;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    class ProductClientResponse {
        private Long id;
        private String name;
        private String description;
        private BigDecimal price;
        private Integer quantity;
        private String category;
        private String sku;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
