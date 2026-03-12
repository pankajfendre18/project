package com.example.order.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ProductClientFallback implements ProductClient {

	@Override
	public ProductClientResponse getProductById(Long id) {
		log.warn("Fallback triggered for getProductById({})", id);
		return null;
	}

	@Override
	public ProductClientResponse updateQuantity(Long id, Integer quantity) {
		log.warn("Fallback triggered for updateQuantity({}, {})", id, quantity);
		return null;
	}
}
