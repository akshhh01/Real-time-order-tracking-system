package com.order.app.service.interfaces;
import java.io.IOException;
import java.util.List;

import com.order.app.dto.CategoryResponse;
import com.order.app.dto.ProductRequest;
import com.order.app.dto.ProductResponse;

public interface ProductService {
    ProductResponse getProduct(Long id);
    List<ProductResponse> getAllProducts();
    ProductResponse updateProduct(Long id, ProductRequest productRequest);
    void deleteProduct(Long id);
	ProductResponse addProduct(ProductRequest request) throws IOException;
	List<ProductResponse> getRecentProduct();
	List<ProductResponse> getLowStockProduct();
	List<ProductResponse> searchProductByName(String name);
	List<CategoryResponse> getCategories();
}

