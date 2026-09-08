package com.demo.application.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.math.BigDecimal;

import org.junit.Test;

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

        assertNotNull("getProduct should never return null", product);
        assertEquals("Product id should be copied from the draft", source.getId(), product.getId());
        assertEquals("Product name should be copied from the draft", "Widget", product.getProductName());
        assertEquals("Price should be copied from the draft", BigDecimal.valueOf(9.99), product.getPrice());
        assertEquals("Stock count should be copied from the draft", Integer.valueOf(5),
                product.getStockCount());
        assertEquals("Availability should be copied from the draft", Availability.AVAILABLE,
                product.getAvailability());
    }
}
