package com.demo.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

import com.demo.application.data.DemoDataInitializer;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.server.PWA;
import com.vaadin.flow.theme.lumo.Lumo;

import jakarta.annotation.PostConstruct;

@SpringBootApplication()
@PWA(name = "Vaadin 25 Demo with Spring Boot 4", shortName = "Demo25-SB4 (converted)")
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("styles.css") // src/main/resources/META-INF/resources/
@Push
@PageTitle("###V25-SB4 (converted)###")
public class Application extends SpringBootServletInitializer
        implements AppShellConfigurator {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(Application.class);

    private final DemoDataInitializer dataInitializer;

    public Application(DemoDataInitializer dataInitializer) {
        this.dataInitializer = dataInitializer;
    }

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(
            SpringApplicationBuilder application) {
        return application.sources(Application.class);
    }

    @PostConstruct
    public void initDemoData() {
        try {
            dataInitializer.initProductsAndCategoriesTransactional();
            // Users are initialized independently so the user table is always
            // populated even if products/categories already exist.
            dataInitializer.initUsersTransactional();
        } catch (Exception e) {
            LOGGER.error("demo_data_init_failed: {}", e.getMessage(), e);
            throw e;
        }
    }

}
