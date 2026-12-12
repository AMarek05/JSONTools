package pl.put.poznan.jsontools;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the JSONTools Spring Boot REST API application.
 */
@SpringBootApplication
public class JsonToolsApplication {

    /**
     * Starts the JSONTools Spring Boot application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(JsonToolsApplication.class, args);
    }
}
