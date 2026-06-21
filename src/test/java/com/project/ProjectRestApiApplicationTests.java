package com.project;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Requires running PostgreSQL on localhost:5432")
class ProjectRestApiApplicationTests {

    @Test
    void contextLoads() {
    }
}
