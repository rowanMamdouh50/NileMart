package org.route.repository;

import  jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.route.common.StoreException;
import org.route.model.Category;
import org.route.model.Product;
import org.springframework.stereotype.Repository;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryProductRepository implements ProductRepository{

    private final ConcurrentHashMap<String, Product> store = new ConcurrentHashMap<>();//ALL PRODUCTS OF THE STORE

    @PostConstruct
    public void load() {
        try (InputStream in = getClass().getResourceAsStream("/products.csv")) {
            if (in == null) {
                throw new StoreException("The catalog could not be loaded.");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                reader.readLine(); // skip the header
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] c = line.split(",");
                    save(new Product(c[0], c[1], Category.valueOf(c[2]),
                            new BigDecimal(c[3]), Integer.parseInt(c[4])));
                }
            }
        } catch (IOException e) {
            throw new StoreException("The catalog could not be loaded.", e);
        }
        System.out.println("Catalog loaded: " + store.size() + " products");
    }

    @PreDestroy
    public void close() {
        System.out.println("Catalog closed.");
    }

    private Product createProduct(
            String sku,
            String name,
            Category category,
            String price,
            int stock) {

        return Product.builder()
                .sku(sku)
                .name(name)
                .category(category)
                .price(new BigDecimal(price))
                .stockQuantity(stock)
                .build();
    }

 @Override
    public List<Product> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public Optional<Product> findById(String s) {
         return Optional.ofNullable(store.get(s));
    }

@Override
public Product save(Product product) {
        store.put(product.getSku(), product);
        return product;
    }

}
