package com.order.app.service.impl;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.order.app.dto.CategoryResponse;
import com.order.app.dto.ProductRequest;
import com.order.app.dto.ProductResponse;
import com.order.app.enums.NotificationType;
import com.order.app.enums.Role;
import com.order.app.exceptions.ResourceNotFoundException;
import com.order.app.model.Category;
import com.order.app.model.Notification;
import com.order.app.model.Product;
import com.order.app.model.User;
import com.order.app.repositories.CategoryRepository;
import com.order.app.repositories.ProductRepository;
import com.order.app.repositories.UserRepository;
import com.order.app.service.interfaces.ProductService;

@Service	
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired ModelMapper mapper;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private UserRepository repository;


    @Override
    public List<CategoryResponse> getCategories(){
    	return categoryRepository.findAll().stream().map(c -> toCatDto(c)).collect(Collectors.toList());
    }
    
    public CategoryResponse toCatDto(Category p) {
    	return new CategoryResponse(
    			p.getId(),
    			p.getName(),
    			p.getProducts().stream().map(o -> toDto(o)).collect(Collectors.toList())
    			);
    }
    
    
        // 🔄 Entity -> DTO
        public ProductResponse toDto(Product product) {
            return new ProductResponse(
                    product.getId(),
                    product.getName(),
                    product.getDescription(),
                    product.getPrice(),
                    product.getStock(),
                    product.getImageData() != null
                            ? Base64.getEncoder().encodeToString(product.getImageData())
                            : null,
                    product.getIsActive(),
                    product.getCategory() != null
                            ? product.getCategory().getName()
                            : null
            );
        }

    
	    @Override
	    public ProductResponse addProduct(ProductRequest request) throws IOException {
	        Category category = categoryRepository.findByName(request.getCategory().toUpperCase())
	                .orElseGet(() -> {
	                    Category newCategory = new Category();
	                    newCategory.setName(request.getCategory().toUpperCase());
	                    return categoryRepository.save(newCategory); // Pehle category save
	                });

	        Product product = new Product();
	        product.setName(request.getName());
	        product.setDescription(request.getDescription());
	        product.setPrice(request.getPrice());
	        product.setStock(request.getStock());
	        product.setCategory(category); // Category set karo
	        product.setIsActive("inable");
	        if (request.getImageFile() != null && !request.getImageFile().isEmpty()) {
	            product.setImageData(request.getImageFile().getBytes());
	        }
	        Product savedProduct = productRepository.save(product);
	        String customerMsg = "🎉 New Product Available: " + savedProduct.getName();
            
	        // ✅ Send notification to all users
	        List<User> users = repository.findAll(); // all users
	        for (User user : users) {
	            Notification notification = new Notification();
	            notification.setCreatedAt(LocalDateTime.now());
	            notification.setMessage(customerMsg);
	            notification.setReferenceId(savedProduct.getId());
	            notification.setType(NotificationType.PRODUCT);
	            notification.setUser(user);
              if(user.getRole().equals(Role.CUSTOMER)) {
	            notificationService.sendToUser(notification); // send via SSE
              }
	        }
	        return toDto(savedProduct);
	    }
	

    @Override
    public ProductResponse getProduct(Long id) {
        Product product2 = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return toDto(product2);
}

    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(p ->  toDto(p))
                .collect(Collectors.toList());
    }
    
    @Override
    public ProductResponse updateProduct(Long id, ProductRequest productRequest) {
        Product product2 = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        product2.setName(productRequest.getName());
        product2.setPrice(productRequest.getPrice());
        product2.setName(productRequest.getName());
        product2.setDescription(productRequest.getDescription());
        product2.setPrice(productRequest.getPrice());
        product2.setStock(productRequest.getStock());
        if (productRequest.getImageFile() != null && !productRequest.getImageFile().isEmpty()) {
            try {
				product2.setImageData(productRequest.getImageFile().getBytes());
            } catch (IOException e) {
				// TODO Auto-generated catch block
				throw new ResourceNotFoundException(e.getMessage());
			}
        }  
        Product savedProduct = productRepository.save(product2);
        String customerMsg = "🎉 New Product Available: " + savedProduct.getName();
        
        // ✅ Send notification to all users
        List<User> users = repository.findAll(); // all users
        for (User user : users) {
            Notification notification = new Notification();
            notification.setCreatedAt(LocalDateTime.now());
            notification.setMessage(customerMsg);
            notification.setReferenceId(savedProduct.getId());
            notification.setType(NotificationType.PRODUCT);
            notification.setUser(user);
          if(user.getRole().equals(Role.CUSTOMER)) {
            notificationService.sendToAll(notification); // send via SSE
          }
        }
        product2 = productRepository.save(product2);
        return toDto(product2);
        }

    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if(product.getIsActive().equals("inable")) {
        	product.setIsActive("disable");
        }
        else {
        	product.setIsActive("inable");
        }
        productRepository.save(product);
    }
    
    
    @Override
    public List<ProductResponse> getRecentProduct(){
        Product latestItem = productRepository.findTopByOrderByIdDesc();
        if (latestItem == null) {
            return new ArrayList<>();  // Return empty list if no data present
        }
        Long latestId = latestItem.getId();
        List<ProductResponse> responses = new ArrayList<>();
        for (long i = latestId; i > latestId - 5 && i > 0; i--) {
            productRepository.findById(i).ifPresent(o -> {
                responses.add(toDto(o));
            });
        }
        return responses;
    }
    
    
    @Override
    public List<ProductResponse> getLowStockProduct(){
    	return productRepository
    			.findByStockLessThanEqual(10)
    			.stream()
    			.map(o -> toDto(o))
    					.collect(Collectors.toList());
    
    }
    
    @Override
    public List<ProductResponse> searchProductByName(String name ){
    	return productRepository.findByName(name).stream()
    			.map(o -> toDto(o))
				.collect(Collectors.toList());
    }

}
