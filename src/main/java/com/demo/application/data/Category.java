package com.demo.application.data;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Represents a product category in the application.
 * <p>
 * Categories are used to label products into logical groups, such as "Books" or
 * "Electronics". Each category has a unique name and can be associated with
 * multiple products.
 */
@Entity
public class Category extends AbstractEntity {

    @NotNull(message = "{category.required}")
    @Size(min = 5, max = 40, message = "{category.length}")
    @Column(name = "category_name", unique = true)
    private String name;

    public Category() {
    }

    /**
     * Copy constructor for creating a new Category instance by copying the
     * properties of an existing Category.
     *
     * @param category
     *            the Category instance to copy from
     */
    public Category(Category category) {
        Objects.requireNonNull(category, "category must not be null");
        setId(category.getId());
        setName(category.getName());
        setVersion(category.getVersion());
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name != null ? name : "";
    }
}
