package com.johan.aptjobtracker;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Test-only settings: an in-memory database (so tests never touch real data)
// and a throwaway login, so the test doesn't need a .env file.
@SpringBootTest(properties = {
	"DB_URL=jdbc:h2:mem:testdb",
	"APP_USERNAME=test",
	"APP_PASSWORD=test",
	"REMEMBER_ME_KEY=test"
})
class AptjobtrackerApplicationTests {

	@Test
	void contextLoads() {
	}

}
