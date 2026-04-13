package com.demo.application.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.application.data.Product;

/**
 * Repository interface for {@link Product} entity. Spring Data JPA will provide
 * the implementation at runtime based on the method signatures defined here, as
 * well as basic CRUD operations.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    // public Product findByProductName(String productName);

    // public List<Product> findByCategory(Category category);

    // public List<Product> findAllByOrderByProductNameAsc();
}
