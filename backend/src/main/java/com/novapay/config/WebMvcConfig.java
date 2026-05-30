package com.novapay.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC Configuration for REST API
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    /**
     * Override resource handlers to prevent static resource serving.
     * This allows the DispatcherServlet to route REST API calls properly.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Don't add any resource handlers - let Spring Security and DispatcherServlet handle routing
        // This prevents the default behavior of mapping / to serve static resources
    }
}
