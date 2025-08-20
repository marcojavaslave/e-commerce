package com.demoapps.ecommerce.database.repository;

import com.demoapps.ecommerce.database.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
