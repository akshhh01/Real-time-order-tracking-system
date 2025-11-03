package com.order.app.service.interfaces;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.order.app.dto.OrderAddressDto;
import com.order.app.dto.OrderRequest;
import com.order.app.dto.OrderResponse;

public interface OrderService {
    OrderResponse placeOrder(OrderRequest orderRequest);
//    OrderResponse getOrder(Long id);
    List<OrderResponse> getOrdersByUser(Long userId);
    void updateOrderStatus(Long orderId, String status);
	List<OrderResponse> getAllOrders();
	Map<String, Object> getTotalSale();
	Double getRevenue(String type);
	Integer getTotalItem(String type);
	List<OrderResponse> findOrderInWeek();
	OrderAddressDto addAddress(OrderAddressDto addressDto);
	List<OrderResponse> getByStatus(String status);
	List<OrderResponse> getByDate(LocalDate start, LocalDate end);
	List<OrderResponse> getDataBefore30Days();
	List<OrderResponse> getOrderHistoryByUser(Long userId);
	byte[] generateInvoice(Long orderId);
	OrderResponse getOrderById(Long orderId);
	List<OrderResponse> getRecentSales();

    
}
