package com.order.app.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private Long userId;
    private String userName;
    private LocalDate createAt;
    private String status;
    private String paymentType;
    private double totalAmmount;
    private List<OrderItemResponse> orderItems;
    private String city;
}
