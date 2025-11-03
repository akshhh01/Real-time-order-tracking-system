package com.order.app.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.order.app.dto.OrderAddressDto;
import com.order.app.dto.OrderRequest;
import com.order.app.dto.OrderResponse;
import com.order.app.model.Order;
import com.order.app.service.impl.NotificationService;
import com.order.app.service.interfaces.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
@Validated
public class OrderController {

    @Autowired
    private OrderService orderService;


    @Autowired
    private NotificationService notificationService;

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody @Validated OrderRequest request) {
    	System.err.println("order placed Request -------------> "+request);
    	 OrderResponse savedOrder = orderService.placeOrder(request);
    	 System.err.println("orders placed =================> " +savedOrder);

        return ResponseEntity.ok(savedOrder);
    }

    @PostMapping("/address")
    public ResponseEntity<?> addAddress(@RequestBody @Valid OrderAddressDto addressDto){
    	System.err.println("order address request =============> " + addressDto);
    	OrderAddressDto orderAddressDto = orderService.addAddress(addressDto);
    	System.err.println("order address response  ----------> "+orderAddressDto);
        return ResponseEntity.ok(orderAddressDto);
    }

    @PostMapping("/{id}/{status}")
    public ResponseEntity<Map<String, String>> OrderStatusUpdate(
            @PathVariable Long id,
            @PathVariable String status) {
    	System.out.print("=====================update status");
    	System.out.println(status);
       orderService.updateOrderStatus(id, status);
       return ResponseEntity.ok(Map.of("message", "status updated " + status));
    }
    
    
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping
    public ResponseEntity<?> getAllOrders() {
    	System.out.println("getAllOrders");
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/revenue/{type}")
    public ResponseEntity<?> getRevenue(@PathVariable String type) {
    	System.out.println(type);
        return ResponseEntity.ok(orderService.getRevenue(type));
    }

    @GetMapping("/sale")
    public ResponseEntity<?> getTotalSale() {
        return ResponseEntity.ok(orderService.getTotalSale());
    }

    @GetMapping("/item/{type}")
    public ResponseEntity<?> getTotalItem(@PathVariable String type) {
        return ResponseEntity.ok(orderService.getTotalItem(type));
    }

    @GetMapping("/week")
    public ResponseEntity<?> findOrderInWeek() {
        return ResponseEntity.ok(orderService.findOrderInWeek());
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getByStatus(@PathVariable String status) {
    	System.out.println(status);
        return ResponseEntity.ok(orderService.getByStatus(status));
    }
    @GetMapping("/{start}/{end}")
    public ResponseEntity<?> getByDate(
            @PathVariable LocalDate start,
            @PathVariable LocalDate end) {

        System.out.println(start + " == " + end);
        return ResponseEntity.ok(orderService.getByDate(start, end));
    }
    
    @GetMapping("/30/days")
    public ResponseEntity<?> getByDate() {

        System.out.println( "==============000000000 == ");
        return ResponseEntity.ok(orderService.getDataBefore30Days());
    }
    
    
    @GetMapping("/history/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrderHistory(@PathVariable Long userId) {
    	System.out.println("getOrderHistory" + userId);
        List<OrderResponse> history = orderService.getOrderHistoryByUser(userId);
        return ResponseEntity.ok(history);
    }

    // ✅ Download Invoice
    @GetMapping("/{orderId}/invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long orderId) {
        byte[] pdf = orderService.generateInvoice(orderId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition
                .attachment()
                .filename("invoice_" + orderId + ".pdf")
                .build());
        System.out.println(headers);
        
        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }
    
    
}
