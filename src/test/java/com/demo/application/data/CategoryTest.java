package com.demo.application.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Category}.
 */
public class CategoryTest {

    @Test
    public void toString_returnsNameWhenNameIsSet() {
        Category category = new Category();
        category.setName("Books");

        assertEquals("Books", category.toString(), "toString should return the category name");
    }

    @Test
    public void toString_returnsEmptyStringWhenNameIsNull() {
        Category category = new Category();

        assertEquals("", category.toString(), "toString should return empty string when name is null");
    }
}
