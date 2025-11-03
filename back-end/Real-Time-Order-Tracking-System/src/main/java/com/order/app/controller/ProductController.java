package com.order.app.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.order.app.dto.ProductRequest;
import com.order.app.dto.ProductResponse;
import com.order.app.exceptions.ResourceNotFoundException;
import com.order.app.service.impl.NotificationService;
import com.order.app.service.interfaces.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
@Validated
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private NotificationService notificationService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponse> createProduct(@ModelAttribute @Validated ProductRequest request) {
       System.out.println(request);
    	try {
            ProductResponse product = productService.addProduct(request);

            String adminMsg = "🆕 New Product Added: " + product.getName() + " (check admin panel)";
            String customerMsg = "🎉 New Product Available: " + product.getName();

            return ResponseEntity.ok(product);
        } catch (IOException e) {
            throw new ResourceNotFoundException(e.getMessage());
        }
    }

    @GetMapping("/{name}")
    public ResponseEntity<?> getProductByName(@PathVariable String name){
    	return ResponseEntity.ok(productService.searchProductByName(name));
    }

    @GetMapping("/category")
    public ResponseEntity<?> getCategory(){
    	return ResponseEntity.ok(productService.getCategories());
    }


    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProduct(id));
    }

    @GetMapping("/all")
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id, 
    		@ModelAttribute @Valid ProductRequest request) {
         String customerMsg = "🎉 some new update on this product : " + request.getName();

//         notificationService.sendToRole("customer", customerMsg);
    	System.out.println(request);
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }
    
    @GetMapping("/recent")
    public ResponseEntity<?> recentProduct() {
        return ResponseEntity.ok(productService.getRecentProduct());
    }
    
    @GetMapping("/low/stock")
    public ResponseEntity<?> lowStock() {
        return ResponseEntity.ok(productService.getLowStockProduct());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id){
    	System.out.println("delete product =================");
    	productService.deleteProduct(id);
    	return ResponseEntity.ok(Map.of("message","product deleted :"));
    }
    
    
 
}
