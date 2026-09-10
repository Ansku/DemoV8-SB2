package com.demo.application.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Draft}.
 */
public class DraftTest {

    @Test
    public void getProduct_returnsProductWithDraftProperties() {
        Product source = new Product();
        source.setId(42L);
        source.setProductName("Widget");
        source.setPrice(BigDecimal.valueOf(9.99));
        source.setStockCount(5);
        source.setAvailability(Availability.AVAILABLE);
        User user = new User(1L, "someuser", "hash", User.Role.USER);

        Draft draft = new Draft(source, user);
        Product product = draft.getProduct();

        assertNotNull(product, "getProduct should never return null");
        assertEquals(source.getId(), product.getId(), "Product id should be copied from the draft");
        assertEquals("Widget", product.getProductName(), "Product name should be copied from the draft");
        assertEquals(BigDecimal.valueOf(9.99), product.getPrice(), "Price should be copied from the draft");
        assertEquals(Integer.valueOf(5), product.getStockCount(), "Stock count should be copied from the draft");
        assertEquals(Availability.AVAILABLE, product.getAvailability(), "Availability should be copied from the draft");
    }
}
