package com.demo.application.data;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link AbstractEntity}.
 */
public class AbstractEntityTest {

    @Test
    public void equals_returnsFalseWhenClassesDiffer() {
        Category category = new Category();
        category.setId(1L);
        Product product = new Product();
        product.setId(1L);

        assertFalse(category.equals(product), "Entities of different classes should not be equal even with the same id");
    }

    @Test
    public void equals_returnsTrueWhenSameInstance() {
        Category category = new Category();
        category.setId(1L);

        assertTrue(category.equals(category), "An entity should be equal to itself");
    }

    @Test
    public void equals_returnsFalseWhenComparedToNull() {
        Category category = new Category();
        category.setId(1L);

        assertFalse(category.equals(null), "An entity should not be equal to null");
    }

    @Test
    public void equals_returnsTrueWhenSameClassAndSameId() {
        Category category = new Category();
        category.setId(1L);
        Category other = new Category();
        other.setId(1L);

        assertTrue(category.equals(other), "Entities of the same class with the same id should be equal");
    }
}
