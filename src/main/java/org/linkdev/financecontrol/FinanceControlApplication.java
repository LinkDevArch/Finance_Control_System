package org.linkdev.financecontrol;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.scheduling.annotation.EnableScheduling;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

/**
 * Main Spring Boot application class for the Finance Control System.
 * This class serves as the entry point for the application and configures
 * the Spring Boot framework with necessary settings.
 *
 * The application provides comprehensive financial management capabilities
 * including expense tracking, income management, debt tracking, and financial goals.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@SpringBootApplication
@EnableScheduling
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class FinanceControlApplication {

    /**
     * Main method that starts the Spring Boot application.
     *
     * @param args command line arguments passed to the application
     */
    public static void main(String[] args) {
        SpringApplication.run(FinanceControlApplication.class, args);
    }
}
