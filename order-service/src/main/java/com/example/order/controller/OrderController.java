package com.example.order.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.model.Order.OrderStatus;
import com.example.order.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

	private final OrderService orderService;

	// ─── CREATE ────────────────────────────────────────────────────────────────

	@PostMapping
	public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
		OrderResponse order = orderService.createOrder(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(order);
	}

	// ─── READ ──────────────────────────────────────────────────────────────────

	@GetMapping
	public ResponseEntity<List<OrderResponse>> getAllOrders() {
		return ResponseEntity.ok(orderService.getAllOrders());
	}

	@GetMapping("/{id}")
	public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
		return ResponseEntity.ok(orderService.getOrderById(id));
	}

	@GetMapping("/number/{orderNumber}")
	public ResponseEntity<OrderResponse> getOrderByNumber(@PathVariable String orderNumber) {
		return ResponseEntity.ok(orderService.getOrderByNumber(orderNumber));
	}

	@GetMapping("/customer/{email}")
	public ResponseEntity<List<OrderResponse>> getOrdersByCustomer(@PathVariable String email) {
		return ResponseEntity.ok(orderService.getOrdersByCustomer(email));
	}

	@GetMapping("/status/{status}")
	public ResponseEntity<List<OrderResponse>> getOrdersByStatus(@PathVariable OrderStatus status) {
		return ResponseEntity.ok(orderService.getOrdersByStatus(status));
	}

	// ─── UPDATE ────────────────────────────────────────────────────────────────

	@PatchMapping("/{id}/status")
	public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
		OrderStatus status = OrderStatus.valueOf(body.get("status").toUpperCase());
		return ResponseEntity.ok(orderService.updateOrderStatus(id, status));
	}

	// ─── DELETE / CANCEL ───────────────────────────────────────────────────────

	@PostMapping("/{id}/cancel")
	public ResponseEntity<Map<String, String>> cancelOrder(@PathVariable Long id) {
		orderService.cancelOrder(id);
		return ResponseEntity.ok(Map.of("message", "Order cancelled successfully", "orderId", id.toString()));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Map<String, String>> deleteOrder(@PathVariable Long id) {
		orderService.deleteOrder(id);
		return ResponseEntity.ok(Map.of("message", "Order deleted", "orderId", id.toString()));
	}
}
