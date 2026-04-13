package com.demo.application.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.application.data.Category;

/**
 * Repository interface for {@link Category} entity. Spring Data JPA will
 * provide the implementation at runtime based on the method signatures defined
 * here, as well as basic CRUD operations.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
