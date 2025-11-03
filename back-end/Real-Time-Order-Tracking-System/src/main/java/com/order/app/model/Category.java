package com.order.app.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(
    name = "category",
    uniqueConstraints = @UniqueConstraint(columnNames = "name") // 🔒 name unique
)
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
    
    // ✅ Bi-directional mapping
    @OneToMany(
        mappedBy = "category",
        fetch = FetchType.EAGER,
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<Product> products;
}
