package com.order.app.service.interfaces;
import java.util.List;

import com.order.app.dto.OrderItemRequest;
import com.order.app.dto.OrderItemResponse;

public interface OrderItemService {
	  OrderItemResponse createOrderItem(OrderItemRequest request);

	    OrderItemResponse getOrderItemById(Long id);

	    List<OrderItemResponse> getAllOrderItems();

		List<OrderItemResponse> getOrderItemByOrder(Long id);

		List<OrderItemResponse> getRecentSales();
}


