package com.enterprise.sentinel;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SentinelApplicationTest {

    @Test
    void contextLoads() {
        // Verifies the Spring ApplicationContext assembles without errors.
        // Requires a test datasource — configure in src/test/resources/application-test.yml
    }
}
