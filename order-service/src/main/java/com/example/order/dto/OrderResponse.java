package com.example.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.example.order.model.Order.OrderStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
	private Long id;
	private String orderNumber;
	private String customerEmail;
	private String customerName;
	private OrderStatus status;
	private BigDecimal totalAmount;
	private String shippingAddress;
	private List<OrderItemResponse> items;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	@Builder
	public static class OrderItemResponse {
		private Long id;
		private Long productId;
		private String productName;
		private String productSku;
		private Integer quantity;
		private BigDecimal unitPrice;
		private BigDecimal subtotal;
	}
}
