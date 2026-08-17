package com.sicmss;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main application class for SICMSS (Salvation In Christ Mission School System)
 * 
 * This is the entry point for the Spring Boot application.
 * Enables JPA auditing for automatic timestamp management on entities.
 */
@SpringBootApplication
@EnableJpaAuditing
public class SicmssApplication {

    public static void main(String[] args) {
        SpringApplication.run(SicmssApplication.class, args);
    }
}
