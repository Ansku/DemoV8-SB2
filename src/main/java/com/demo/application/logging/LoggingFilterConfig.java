package com.demo.application.logging;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * Registers servlet filters related to logging.
 */
@Configuration
public class LoggingFilterConfig {

    @Bean
    public FilterRegistrationBean<UserIdMdcFilter> userIdMdcFilter() {
        FilterRegistrationBean<UserIdMdcFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new UserIdMdcFilter());
        registration.addUrlPatterns("/*");
        registration.setName("userIdMdcFilter");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }
}