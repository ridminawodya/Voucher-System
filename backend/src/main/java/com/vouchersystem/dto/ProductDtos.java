package com.vouchersystem.dto;

import com.vouchersystem.model.Product;
import com.vouchersystem.model.ProductSource;
import com.vouchersystem.util.Money;

public class ProductDtos {

    public record ProductResponse(
            String id,
            String name,
            String description,
            double price,
            String imageUrl,
            String category,
            ProductSource source,
            Integer stockQuantity
    ) {
        public static ProductResponse from(Product p) {
            return new ProductResponse(
                    p.getId(),
                    p.getName(),
                    p.getDescription(),
                    Money.round(p.getPrice()),
                    p.getImageUrl(),
                    p.getCategory(),
                    p.getSource(),
                    p.getStockQuantity()
            );
        }
    }
}
