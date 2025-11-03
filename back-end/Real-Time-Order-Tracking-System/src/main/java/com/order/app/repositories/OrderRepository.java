package com.order.app.repositories;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.order.app.enums.OrderStatus;
import com.order.app.model.Order;
import com.order.app.model.User;




public interface OrderRepository extends JpaRepository<Order, Long> {

	List<Order> findByCreateAt(LocalDate createdAt);
	  List<Order> findByCreateAtBetween(LocalDate start, LocalDate end);
	  List<Order> findByStatus(OrderStatus status);
	  List<Order> findByUser(User user);
	  Order findFirstByOrderByIdDesc();
}
