package com.demo.application.data;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Represents a draft version of a product that is being edited by a user.
 * <p>
 * A Draft is associated with a single User and contains the editable properties
 * of a Product. It allows users to make changes to a product without affecting
 * the live version until they choose to publish it.
 */
@Entity
public class Draft extends AbstractEntity {

    @Column(name = "product_id")
    private Long productId;

    @OneToOne
    @JoinColumn(name = "user_id")
    @NotNull
    private User user;

    @Column(name = "product_name")
    @NotNull
    @Size(min = 2, max = 200)
    private String productName = "";

    @Column(name = "price")
    @NotNull
    private BigDecimal price = BigDecimal.ZERO;

    @ManyToMany(fetch = FetchType.EAGER, cascade = { CascadeType.MERGE,
            CascadeType.DETACH })
    @JoinTable(name = "draft_category", joinColumns = @JoinColumn(name = "draft_id"), inverseJoinColumns = @JoinColumn(name = "category_id"))
    @NotNull
    private Set<Category> categories = new HashSet<>();

    @Column(name = "stock_count")
    @NotNull
    private Integer stockCount = 0;

    @Enumerated(EnumType.STRING)
    @NotNull
    private Availability availability = Availability.COMING;

    public Draft() {
    }

    /**
     * Constructs a new Draft object with the specified product and user.
     *
     * @param product
     *            the product associated with the draft
     * @param user
     *            the user associated with the draft
     */
    public Draft(Product product, User user) {
        Objects.requireNonNull(product, "product must not be null");
        Objects.requireNonNull(user, "user must not be null");
        setProductId(product.getId());
        setProductName(product.getProductName());
        setPrice(product.getPrice());
        setCategories(product.getCategories());
        setStockCount(product.getStockCount());
        setAvailability(product.getAvailability());
        setUser(user);
    }

    /**
     * Converts the current Draft instance to a Product instance.
     *
     * @return a Product instance with properties copied from the current Draft
     *         instance.
     */
    public Product toProduct() {
        Product product = new Product();
        product.setId(getProductId());
        product.setProductName(getProductName());
        product.setPrice(getPrice());
        product.setCategories(getCategories());
        product.setStockCount(getStockCount());
        product.setAvailability(getAvailability());
        return product;
    }

    private Long getProductId() {
        return productId;
    }

    private void setProductId(Long productId) {
        this.productId = productId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public void setCategories(@NotNull Set<Category> categories) {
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

    public Product getProduct() {
        return toProduct();
    }
}
