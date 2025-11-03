package com.order.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.order.app.dto.OrderItemRequest;
import com.order.app.dto.OrderItemResponse;
import com.order.app.service.interfaces.OrderItemService;
import com.order.app.service.interfaces.OrderService;

@RestController
@RequestMapping("/api/order-items")
@Validated
public class OrderItemController {

    @Autowired
    private OrderItemService orderItemService;
    @Autowired private OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderItemResponse> createOrderItem(@RequestBody @Validated OrderItemRequest request) {
    	OrderItemResponse itemResponse = orderItemService.createOrderItem(request);
    	System.err.println("order iteam ========> " + request);
    	System.err.println("order item response --------->"+itemResponse);
    	return ResponseEntity.ok(itemResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderItemByOrder(@PathVariable Long id) {
     List<OrderItemResponse> itemResponse=	orderItemService.getOrderItemByOrder(id);
     System.out.println(itemResponse);
        return ResponseEntity.ok(itemResponse);
    }
    
    @GetMapping()
    public ResponseEntity<List<OrderItemResponse>> getAllOrderItems() {
    	System.out.println("123456789");
        return ResponseEntity.ok(orderItemService.getAllOrderItems());
    }
    @GetMapping("/recent")
    public ResponseEntity<?> getRecentOrderItems() {
    	System.out.println("123456789");
        return ResponseEntity.ok(orderService.getRecentSales());
    }
}
