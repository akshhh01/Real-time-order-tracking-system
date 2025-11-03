package com.order.app.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {

    @NotNull(message = "User ID is required")
    private Long userId;
    @NotBlank(message = "Order status is required")
    private String status;  // e.g., PENDING, CONFIRMED, DELIVERED
    private String paymentType;
    private List<OrderItemRequest> orderItems;
    @NotNull(message = "address Id is required")
    private Long addressId;
}
