package com.enterprise.sentinel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Enterprise Architect Sentinel Backend.
 * Spring Boot 4.0.3 application with Spring AI 2.0 and Java 21 Virtual Threads.
 */
@SpringBootApplication
public class SentinelBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(SentinelBackendApplication.class, args);
    }
}
