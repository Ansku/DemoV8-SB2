package com.demo.application.data;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Unit tests for {@link Category}.
 */
public class CategoryTest {

    @Test
    public void toString_returnsNameWhenNameIsSet() {
        Category category = new Category();
        category.setName("Books");

        assertEquals("toString should return the category name", "Books", category.toString());
    }

    @Test
    public void toString_returnsEmptyStringWhenNameIsNull() {
        Category category = new Category();

        assertEquals("toString should return empty string when name is null", "",
                category.toString());
    }
}
