package org.route.service;

import org.route.model.Cart;
import org.route.model.CartItem;

public class CartService {
    private final ProductService productService;
    private final Cart cart = new Cart();

    public CartService(ProductService productService) {
        this.productService = productService;
    }
    public void add(String sku, int qty){
        cart.getItems().merge(sku, new CartItem(sku, qty),
                (old, added) -> { old.setQuantity(old.getQuantity() + qty); return old; });

    }

}
