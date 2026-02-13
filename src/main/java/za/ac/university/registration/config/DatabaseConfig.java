package za.ac.university.registration.config;

import org.springframework.context.annotation.Configuration;

/**
 * Database configuration
 * Additional database configuration beyond what application.properties provides
 * Uses Spring Boot auto-configuration for most settings
 */
@Configuration
public class DatabaseConfig {
    // Spring Boot auto-configures the DataSource, EntityManagerFactory,
    // and TransactionManager from application.properties
    // Add custom database beans here if needed
}
