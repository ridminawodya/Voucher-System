package com.vouchersystem.service;

import com.vouchersystem.exception.ApiException;
import com.vouchersystem.model.Product;
import com.vouchersystem.model.ProductSource;
import com.vouchersystem.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> list(ProductSource source) {
        return source == null
                ? productRepository.findByActiveTrue()
                : productRepository.findBySourceAndActiveTrue(source);
    }

    public Product getById(String id) {
        return productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
    }
}
