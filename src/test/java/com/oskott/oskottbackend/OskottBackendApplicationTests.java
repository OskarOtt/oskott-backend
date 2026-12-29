package com.oskott.oskottbackend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "jwt.secret=test-only-secret-key-at-least-32-bytes-long")
class OskottBackendApplicationTests {

    @Test
    void contextLoads() {
    }

}
