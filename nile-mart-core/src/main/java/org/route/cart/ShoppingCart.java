package org.route.cart;


import lombok.Getter;
import org.route.common.Money;
import org.route.common.OutOfStockException;
import org.route.common.StoreException;
import org.route.model.Customer;
import org.route.model.Product;
import org.route.service.ProductService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Scope("prototype")
public class ShoppingCart {

    private final ProductService productService;
    private final int maxQuantity;
    // LinkedHashMap: keeps the order in which products were added
    private final Map<String, Integer> lines = new LinkedHashMap<>();

    @Getter private int number;
    @Getter private Customer customer;

    public ShoppingCart(ProductService productService,
                        @Value("${store.max-quantity-per-product}") int maxQuantity) {
        this.productService = productService;
        this.maxQuantity = maxQuantity;
    }

    public void open(int number, Customer customer) {
        if (this.customer != null) {
            throw new IllegalStateException("This cart is already open.");
        }
        this.number = number;
        this.customer = customer;
    }

    public synchronized void addItem(String sku, int qty) {
        if (qty < 1) {
            throw new StoreException("The quantity must be at least 1.");          // WEB-01
        }
        Product product = productService.findBySku(sku);                           // product exists
        int stock = product.getStockQuantity();
        if (stock == 0) {
            throw new OutOfStockException(product.getName() + " is out of stock."); // CART-01
        }
        int newQty = lines.getOrDefault(sku, 0) + qty;                             // CART-02
        if (newQty > maxQuantity) {
            throw new StoreException("You can add at most " + maxQuantity
                    + " of " + product.getName() + ".");                           // CART-03
        }
        if (newQty > stock) {
            throw new OutOfStockException("Only " + stock + " available for "
                    + product.getName() + ".");                                    // CART-03
        }
        lines.put(sku, newQty);
    }

    public synchronized BigDecimal subtotal() {
        return lines.entrySet().stream()
                .map(e -> productService.getPrice(e.getKey(), e.getValue()))
                .reduce(Money.ZERO, BigDecimal::add);
    }

    public synchronized boolean isEmpty() {
        return lines.isEmpty();
    }

    public synchronized void clear() {
        lines.clear();
    }

    public synchronized Map<String, Integer> lines() {
        return Collections.unmodifiableMap(lines);
    }

    public synchronized CartView view() {
        List<LineView> lineViews = lines.entrySet().stream()
                .map(e -> {
                    Product p = productService.findBySku(e.getKey());
                    return new LineView(e.getKey(), p.getName(), e.getValue(),
                            productService.getPrice(e.getKey(), e.getValue()));
                })
                .toList();
        int itemCount = lines.values().stream().mapToInt(Integer::intValue).sum();
        return new CartView(number, customer, lineViews, itemCount, subtotal(), isEmpty());
    }
}

