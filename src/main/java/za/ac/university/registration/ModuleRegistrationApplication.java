package za.ac.university.registration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Main entry point for the University Module Registration application
 * Demonstrates the use of Spring Boot auto-configuration and component scanning
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
public class ModuleRegistrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ModuleRegistrationApplication.class, args);
    }
}
