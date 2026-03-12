package com.example.order.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.order.client.ProductClient;
import com.example.order.client.ProductClient.ProductClientResponse;
import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.dto.OrderResponse.OrderItemResponse;
import com.example.order.exception.OrderNotFoundException;
import com.example.order.model.Order;
import com.example.order.model.Order.OrderStatus;
import com.example.order.model.OrderItem;
import com.example.order.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    // ─── CREATE ────────────────────────────────────────────────────────────────

    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerEmail());

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

		for (OrderRequest.OrderItemRequest itemRequest : request.getItems()) {
			ProductClientResponse product = productClient.getProductById(itemRequest.getProductId());

			if (product == null) {
				throw new RuntimeException("Product not found or service unavailable: id=" + itemRequest.getProductId());
			}

			if (product.getQuantity() < itemRequest.getQuantity()) {
				throw new RuntimeException("Insufficient stock for product: " + product.getName() + " (available: " + product.getQuantity() + ")");
			}

			BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
			totalAmount = totalAmount.add(subtotal);

            OrderItem item = OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .productSku(product.getSku())
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(product.getPrice())
                    .subtotal(subtotal)
                    .build();

            orderItems.add(item);
        }

        Order order = Order.builder()
                .orderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .customerEmail(request.getCustomerEmail())
                .customerName(request.getCustomerName())
                .shippingAddress(request.getShippingAddress())
                .status(OrderStatus.PENDING)
                .totalAmount(totalAmount)
                .items(new ArrayList<>())
                .build();

		Order savedOrder = orderRepository.save(order);

		// Set the bidirectional relationship
		for (OrderItem item : orderItems) {
			item.setOrder(savedOrder);
			savedOrder.getItems().add(item);
		}

		Order finalOrder = orderRepository.save(savedOrder);
		log.info("Order created with number: {}", finalOrder.getOrderNumber());
		return mapToResponse(finalOrder);
    }

    // ─── READ ──────────────────────────────────────────────────────────────────

	@Transactional(readOnly = true)
	public List<OrderResponse> getAllOrders() {
		return orderRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public OrderResponse getOrderById(Long id) {
		Order order = orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
		return mapToResponse(order);
	}

	@Transactional(readOnly = true)
	public OrderResponse getOrderByNumber(String orderNumber) {
		Order order = orderRepository.findByOrderNumber(orderNumber)
				.orElseThrow(() -> new OrderNotFoundException(orderNumber));
		return mapToResponse(order);
	}

	@Transactional(readOnly = true)
	public List<OrderResponse> getOrdersByCustomer(String email) {
		return orderRepository.findByCustomerEmail(email).stream().map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
		return orderRepository.findByStatus(status).stream().map(this::mapToResponse).collect(Collectors.toList());
	}

	// ─── UPDATE ────────────────────────────────────────────────────────────────

	public OrderResponse updateOrderStatus(Long id, OrderStatus newStatus) {
		log.info("Updating status of order {} to {}", id, newStatus);
		Order order = orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
		order.setStatus(newStatus);
		return mapToResponse(orderRepository.save(order));
	}

	// ─── DELETE ────────────────────────────────────────────────────────────────

	public void cancelOrder(Long id) {
		log.info("Cancelling order with id: {}", id);
		Order order = orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));

		if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
			throw new RuntimeException("Cannot cancel order that is already " + order.getStatus());
		}

		order.setStatus(OrderStatus.CANCELLED);
		orderRepository.save(order);
		log.info("Order {} cancelled successfully", id);
	}

	public void deleteOrder(Long id) {
		if (!orderRepository.existsById(id)) {
			throw new OrderNotFoundException(id);
		}
		orderRepository.deleteById(id);
		log.info("Order {} deleted", id);
	}

    // ─── MAPPER ────────────────────────────────────────────────────────────────

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .productSku(item.getProductSku())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerEmail(order.getCustomerEmail())
                .customerName(order.getCustomerName())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress())
                .items(items)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
