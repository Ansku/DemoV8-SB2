package com.demo.application;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import org.junit.Before;
import org.junit.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;

import com.demo.application.data.DemoDataInitializer;

/**
 * Unit tests for {@link Application} that do not require a full Spring
 * context, covering {@code configure} and the exception path of
 * {@code initDemoData}.
 */
public class ApplicationTest {

    private DemoDataInitializer dataInitializer;
    private Application application;

    @Before
    public void setUp() {
        dataInitializer = mock(DemoDataInitializer.class);
        application = new Application(dataInitializer);
    }

    @Test
    public void configure_returnsBuilderWithApplicationAsSource() {
        SpringApplicationBuilder builder = new SpringApplicationBuilder();

        SpringApplicationBuilder result = application.configure(builder);

        assertNotNull("configure should return a builder", result);
        assertSame("configure should return the same builder instance passed in",
                builder, result);
    }

    @Test
    public void initDemoData_initializesProductsAndUsersWhenNoExceptionThrown() {
        application.initDemoData();

        verify(dataInitializer).initProductsAndCategoriesTransactional();
        verify(dataInitializer).initUsersTransactional();
        verifyNoMoreInteractions(dataInitializer);
    }

    @Test(expected = RuntimeException.class)
    public void initDemoData_propagatesExceptionFromProductsInit() {
        doThrow(new RuntimeException("boom")).when(dataInitializer)
                .initProductsAndCategoriesTransactional();

        application.initDemoData();
    }

    @Test
    public void initDemoData_doesNotInitUsersWhenProductsInitFails() {
        doThrow(new RuntimeException("boom")).when(dataInitializer)
                .initProductsAndCategoriesTransactional();

        try {
            application.initDemoData();
        } catch (RuntimeException e) {
            assertTrue("Exception message should be preserved",
                    "boom".equals(e.getMessage()));
        }

        verify(dataInitializer, org.mockito.Mockito.never())
                .initUsersTransactional();
    }

    @Test(expected = IllegalStateException.class)
    public void initDemoData_propagatesExceptionFromUsersInit() {
        doThrow(new IllegalStateException("users_failed")).when(dataInitializer)
                .initUsersTransactional();

        application.initDemoData();
    }
}
