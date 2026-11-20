package com.hogiabao7725.barofy.ai.enums;

import com.hogiabao7725.barofy.entity.Product;
import lombok.Getter;

@Getter
public enum ProductStockStatus {

    IN_STOCK(0),
    OUT_OF_STOCK(1),
    DISCONTINUED(2);

    private final int priority;

    ProductStockStatus(int priority) {
        this.priority = priority;
    }

    public static ProductStockStatus from(Product product) {
        if (!product.isActive() || !product.getCategory().isActive()) {
            return DISCONTINUED;
        }
        if (product.getStock() <= 0) {
            return OUT_OF_STOCK;
        }
        return IN_STOCK;
    }
}
