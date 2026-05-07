package com.demo.application.data;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Product entity representing a product in the system.
 * <p>
 * Every product can belong to multiple categories, such as "Books" or
 * "Electronics". Each product has a name, price, stock count, and availability
 * status.
 */
@Entity
public class Product extends AbstractEntity {

    @NotNull(message = "{product.name.required}")
    @Size(min = 2, max = 200, message = "{product.name.size}")
    @Column(name = "product_name")
    private String productName = "";

    @Min(value = 0, message = "{price.not.negative}")
    @Column(name = "price")
    private BigDecimal price = BigDecimal.ZERO;

    // Using Eager as the category is shown in the Grid, Lazy would not help
    // performance.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "product_category", joinColumns = @JoinColumn(name = "product_id"), inverseJoinColumns = @JoinColumn(name = "category_id"))
    private Set<Category> categories = new HashSet<>();

    @Min(value = 0, message = "{stock.not.negative}")
    @NotNull(message = "{stock.required}")
    @Column(name = "stock_count")
    private Integer stockCount = 0;

    @NotNull(message = "{availability.required}")
    @Column(name = "availability")
    @Enumerated(EnumType.STRING)
    private Availability availability = Availability.COMING;

    public Product() {
    }

    /**
     * Copy constructor for creating a new Product instance by copying the
     * properties of another Product instance.
     *
     * @param other
     *            the Product instance to copy from
     * @throws NullPointerException
     *             if the provided Product instance is null
     */
    public Product(Product other) {
        Objects.requireNonNull(other, "other product must not be null");
        setId(other.getId());
        setVersion(other.getVersion());
        updateFrom(other);
    }

    public void updateFrom(Product product) {
        setProductName(product.getProductName());
        setPrice(product.getPrice());
        setCategories(product.getCategories());
        setStockCount(product.getStockCount());
        setAvailability(product.getAvailability());
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Set<Category> getCategories() {
        return categories;
    }

    public void setCategories(Set<Category> categories) {
        this.categories = categories;
    }

    public Integer getStockCount() {
        return stockCount;
    }

    public void setStockCount(Integer stockCount) {
        this.stockCount = stockCount;
    }

    public Availability getAvailability() {
        return availability;
    }

    public void setAvailability(Availability availability) {
        this.availability = availability;
    }
}
