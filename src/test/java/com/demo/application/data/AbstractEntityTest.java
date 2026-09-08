package com.demo.application.data;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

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

        assertFalse("Entities of different classes should not be equal even with the same id",
                category.equals(product));
    }

    @Test
    public void equals_returnsTrueWhenSameInstance() {
        Category category = new Category();
        category.setId(1L);

        assertTrue("An entity should be equal to itself", category.equals(category));
    }

    @Test
    public void equals_returnsFalseWhenComparedToNull() {
        Category category = new Category();
        category.setId(1L);

        assertFalse("An entity should not be equal to null", category.equals(null));
    }

    @Test
    public void equals_returnsTrueWhenSameClassAndSameId() {
        Category category = new Category();
        category.setId(1L);
        Category other = new Category();
        other.setId(1L);

        assertTrue("Entities of the same class with the same id should be equal",
                category.equals(other));
    }
}
