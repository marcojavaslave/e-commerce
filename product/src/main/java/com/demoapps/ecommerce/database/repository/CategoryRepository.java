package com.demoapps.ecommerce.database.repository;

import com.demoapps.ecommerce.database.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
