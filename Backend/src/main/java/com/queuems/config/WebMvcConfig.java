package com.queuems.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PATCH", "DELETE", "PUT", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve Frontend files directly when accessed through Spring Boot
        File frontendDir = new File("../Frontend");
        if (!frontendDir.exists()) {
            frontendDir = new File("Frontend");
        }

        if (frontendDir.exists()) {
            String location = frontendDir.toURI().toString();
            registry.addResourceHandler("/**")
                    .addResourceLocations(location, "classpath:/static/");
        }
    }
}
