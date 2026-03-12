package com.example.product.exception;

public class DuplicateSkuException extends RuntimeException {
	
	private static final long serialVersionUID = 1L;

	public DuplicateSkuException(String sku) {
		super("Product with SKU already exists: " + sku);
	}
}
