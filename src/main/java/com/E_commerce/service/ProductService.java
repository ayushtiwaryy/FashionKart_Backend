package com.E_commerce.service;

import com.E_commerce.exception.ProductException;
import com.E_commerce.model.Product;
import com.E_commerce.model.Seller;
import com.E_commerce.request.CreateProductRequest;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductService {

    Product createproduct(CreateProductRequest req, Seller seller);

    void deleteProduct(Long productId) throws ProductException;

    Product updateproduct(Long productId, Product product) throws ProductException;

    Product findProductById(Long productId) throws ProductException;

    List<Product> searchProduct(String query);

    Page<Product> getAllProducts(String category, String brand, String colors, String sizes, Integer minPrice, Integer maxPrice, String minDiscount, String sort, String stock, Integer pageNumber);

    List<Product> getProductBySellerId(Long sellerId);

    List<Product> searchProducts(String query);

    Page<Product> getAllProduct(
            String category,
            String brand,
            String color,
            String size,
            Integer minPrice,
            Integer maxPrice,
            Integer minDiscount,
            String sort,
            String stock,
            Integer pageNumber
    );
}