package com.novapay;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.modelmapper.ModelMapper;

/**
 * Main Spring Boot Application for NovaPay Digital Bank API
 * 
 * This application provides a comprehensive REST API for banking operations including:
 * - User authentication and authorization
 * - Account management
 * - Transaction processing
 * - Payment operations
 */
@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "NovaPay Digital Bank API",
        version = "1.0.0",
        description = "Modern Banking Web Application - REST API Backend",
        contact = @Contact(
            name = "NovaPay Team",
            email = "support@novapay.com"
        ),
        license = @License(
            name = "MIT",
            url = "https://opensource.org/licenses/MIT"
        )
    ),
    servers = {
        @Server(
            url = "http://localhost:8080/api",
            description = "Local Development Server"
        ),
        @Server(
            url = "https://api.novapay.com",
            description = "Production Server"
        )
    }
)
public class NovapayApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(NovapayApiApplication.class, args);
    }

    /**
     * Configure ModelMapper bean for DTO conversion
     */
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}
