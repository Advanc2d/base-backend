package com.base.backend.config;

import com.base.backend.infra.filter.LoggingFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<LoggingFilter> loggingFilterRegistration() {

        FilterRegistrationBean<LoggingFilter> registration = new FilterRegistrationBean<>();
        LoggingFilter loggingFilter = new LoggingFilter();
        registration.setFilter(loggingFilter);

        registration.addUrlPatterns("/*");
        registration.setName("LoggingFilter");
        registration.setOrder(1);

        return registration;
    }
}
