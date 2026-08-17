package com.vouchersystem.repository;

import com.vouchersystem.model.Product;
import com.vouchersystem.model.ProductSource;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProductRepository extends MongoRepository<Product, String> {
    List<Product> findByActiveTrue();
    List<Product> findBySourceAndActiveTrue(ProductSource source);
}
