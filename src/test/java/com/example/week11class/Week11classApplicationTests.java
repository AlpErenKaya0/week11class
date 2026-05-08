package com.example.week11class;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class Week11classApplicationTests {

	@Test
	void contextLoads() {
	}

}
