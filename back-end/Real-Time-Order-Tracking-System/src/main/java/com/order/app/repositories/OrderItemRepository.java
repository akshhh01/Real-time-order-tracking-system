package com.order.app.repositories;
import org.springframework.data.jpa.repository.JpaRepository;

import com.order.app.model.OrderItem;
import com.order.app.model.Order;
import java.util.List;


public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
	List<OrderItem> findByOrder(Order order);
	OrderItem findTopByOrderByIdDesc();

}
