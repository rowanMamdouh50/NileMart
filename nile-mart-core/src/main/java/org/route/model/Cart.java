package org.route.model;

import java.util.HashMap;
import java.util.Map;

public class Cart {
    private final HashMap<String, CartItem> cartItems = new HashMap<>();

    public static void addItem(String s, int i) {

    }

    public HashMap<String, CartItem> getItems() { return cartItems; }
}
