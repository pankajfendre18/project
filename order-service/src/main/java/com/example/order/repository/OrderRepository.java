package com.example.order.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.order.model.Order;
import com.example.order.model.Order.OrderStatus;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
	Optional<Order> findByOrderNumber(String orderNumber);

	List<Order> findByCustomerEmail(String customerEmail);

	List<Order> findByStatus(OrderStatus status);

	boolean existsByOrderNumber(String orderNumber);
}
