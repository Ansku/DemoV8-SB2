package com.demo.application;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

    @BeforeEach
    public void setUp() {
        dataInitializer = mock(DemoDataInitializer.class);
        application = new Application(dataInitializer);
    }

    @Test
    public void configure_returnsBuilderWithApplicationAsSource() {
        SpringApplicationBuilder builder = new SpringApplicationBuilder();

        SpringApplicationBuilder result = application.configure(builder);

        assertNotNull(result, "configure should return a builder");
        assertSame(builder, result, "configure should return the same builder instance passed in");
    }

    @Test
    public void initDemoData_initializesProductsAndUsersWhenNoExceptionThrown() {
        application.initDemoData();

        verify(dataInitializer).initProductsAndCategoriesTransactional();
        verify(dataInitializer).initUsersTransactional();
        verifyNoMoreInteractions(dataInitializer);
    }

    @Test
    public void initDemoData_propagatesExceptionFromProductsInit() {
        doThrow(new RuntimeException("boom")).when(dataInitializer)
                .initProductsAndCategoriesTransactional();

        assertThrows(RuntimeException.class, () -> application.initDemoData());
    }

    @Test
    public void initDemoData_doesNotInitUsersWhenProductsInitFails() {
        doThrow(new RuntimeException("boom")).when(dataInitializer)
                .initProductsAndCategoriesTransactional();

        try {
            application.initDemoData();
        } catch (RuntimeException e) {
            assertTrue("boom".equals(e.getMessage()), "Exception message should be preserved");
        }

        verify(dataInitializer, org.mockito.Mockito.never())
                .initUsersTransactional();
    }

    @Test
    public void initDemoData_propagatesExceptionFromUsersInit() {
        doThrow(new IllegalStateException("users_failed")).when(dataInitializer)
                .initUsersTransactional();

        assertThrows(IllegalStateException.class,
                () -> application.initDemoData());
    }
}
