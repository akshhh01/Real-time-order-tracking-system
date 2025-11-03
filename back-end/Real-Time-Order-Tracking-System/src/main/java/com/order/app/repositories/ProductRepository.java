package com.order.app.repositories;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.order.app.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
	Product findTopByOrderByIdDesc();
	List<Product> findByStockLessThanEqual(Integer threshold);
	List<Product> findByName(String name);
}


