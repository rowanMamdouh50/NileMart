package org.route.model;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter

@ToString

@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Product {

    @EqualsAndHashCode.Include
    private final String sku;
    private final String name;
    private final Category category;
    private final BigDecimal price;
    @Setter
    private int stockQuantity;

    public Product(String sku, String name, Category category,
                   BigDecimal price, int stockQuantity) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }
}

