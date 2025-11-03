package com.order.app.dto;

import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private Double price;   
    private Integer stock;
    @Lob  // Large Object
    private String imageData;
    private String isActive;
    private String category;
}
