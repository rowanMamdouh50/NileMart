package org.route.repository;

import org.route.model.Product;


import java.util.Optional;

//@org.springframework.stereotype.Repository
public interface ProductRepository extends BasicRepository<Product,String> {
     default Optional<Product> findBySku(String sku) {
        return findById(sku);
    }

}


