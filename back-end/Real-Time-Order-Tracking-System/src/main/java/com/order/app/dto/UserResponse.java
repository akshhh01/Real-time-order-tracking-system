package com.order.app.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String mobile;
    private String password;
    private LocalDate createdAt;
    private String role;
    private boolean isActive;
    private List<OrderResponse> orders = new ArrayList<>();
    private List<OrderAddressDto> addresses = new ArrayList<>();
}
