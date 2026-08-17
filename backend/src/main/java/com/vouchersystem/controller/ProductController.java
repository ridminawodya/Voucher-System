package com.vouchersystem.controller;

import com.vouchersystem.dto.ProductDtos.ProductResponse;
import com.vouchersystem.model.ProductSource;
import com.vouchersystem.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> list(@RequestParam(required = false) ProductSource source) {
        return productService.list(source).stream().map(ProductResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable String id) {
        return ProductResponse.from(productService.getById(id));
    }
}
