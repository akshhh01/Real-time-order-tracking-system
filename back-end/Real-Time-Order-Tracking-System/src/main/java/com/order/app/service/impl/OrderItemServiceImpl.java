package com.order.app.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.order.app.dto.OrderItemRequest;
import com.order.app.dto.OrderItemResponse;
import com.order.app.exceptions.ResourceNotFoundException;
import com.order.app.model.Order;
import com.order.app.model.OrderItem;
import com.order.app.model.Product;
import com.order.app.repositories.OrderItemRepository;
import com.order.app.repositories.OrderRepository;
import com.order.app.repositories.ProductRepository;
import com.order.app.service.interfaces.OrderItemService;

import jakarta.transaction.Transactional;



@Service
public class OrderItemServiceImpl implements OrderItemService {

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;
    
    
    
    
    public void setOrders(long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        List<OrderItem> items = orderItemRepository.findByOrder(order);

        // Sum all item totals
        double total = items.stream()
                            .mapToDouble(item -> item.getUnitPrice() * item.getQuantity())
                            .sum();

        order.setTotalAmmount(total);
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public OrderItemResponse createOrderItem(OrderItemRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + request.getOrderId()));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        if (product.getStock() < request.getQuantity()) {
            throw new IllegalStateException("Insufficient stock for product: " + product.getName());
        }

        // Create OrderItem
        OrderItem orderItem = OrderItem.builder()
                .order(order)
                .product(product)
                .quantity(request.getQuantity())
                .unitPrice(product.getPrice())
                .build();

        orderItemRepository.save(orderItem);

        // Update product stock
        product.setStock(product.getStock() - request.getQuantity());
        productRepository.save(product);
         
        
        // Recalculate total amount for the order
        double total = orderItemRepository.findByOrder(order)
                .stream()
                .mapToDouble(item -> item.getUnitPrice() * item.getQuantity())
                .sum();
 System.out.println(total);
        order.setTotalAmmount(total);
        orderRepository.save(order); // ✅ save updated total

        return OrderItemResponse.builder()
                .id(orderItem.getId())
                .orderId(order.getId())
                .productId(product.getId())
                .productName(product.getName())
                .quantity(orderItem.getQuantity())
                .unitPrice(orderItem.getUnitPrice())
                .build();
    }




    @Override
    public OrderItemResponse getOrderItemById(Long id) {
        OrderItem orderItem = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found with id: " + id));
         
        return mapToResponse(orderItem);
    }
    
    @Override
    public List<OrderItemResponse> getOrderItemByOrder(Long id) {
//    	System.out.println(id);
    	Order order = orderRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("order not found !"));
//        System.out.println("order -> "+order.toString());
    	List<OrderItem> orderItem = orderItemRepository.findByOrder(order);
//        System.out.println("orderItem -> "+orderItem);
//    	orderItem.stream().forEach(o -> System.out.println(o));
      
        return orderItem.stream().map(o-> mapToResponse(o)).collect(Collectors.toList());
    }

    @Override
    public List<OrderItemResponse> getAllOrderItems() {
        return orderItemRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private OrderItemResponse mapToResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getOrder().getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice()
        );
    }
    
    
    @Override
    public List<OrderItemResponse> getRecentSales() {
        
        // 1️⃣ Get the most recent OrderItem
        OrderItem latestItem = orderItemRepository.findTopByOrderByIdDesc();
        if (latestItem == null) {
            return new ArrayList<>();  // Return empty list if no data present
        }
        
        Long latestId = latestItem.getId();

        List<OrderItemResponse> responses = new ArrayList<>();

        // 2️⃣ Loop last 7 IDs (assuming IDs are sequential)
        for (long i = latestId; i > latestId - 7 && i > 0; i--) {
            orderItemRepository.findById(i).ifPresent(orderItem -> {
                responses.add(mapToResponse(orderItem));
            });
        }
        System.out.println(responses);
        return responses;
    }

    
    

}
