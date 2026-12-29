package de.nikdev.foodtracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/** Guards the fixed data of spring-boot:test-run against migrations it no longer fits. */
@DataJdbcTest
@ActiveProfiles("env_dev-testcontainers")
@Import(TestcontainersConfiguration.class)
class DevDataTest {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void devProductsAreLoaded() {
		assertThat(jdbcTemplate.queryForList("SELECT name FROM products", String.class))
			.containsExactlyInAnyOrder("Banana", "Banana", "Chicken breast", "Olive oil", "Skyr", "Spaghetti");
	}

	@Test
	void devArticlesAreLinkedToProducts() {
		assertThat(jdbcTemplate.queryForList("""
				SELECT a.name FROM articles a
				JOIN article_products ap ON ap.article_id = a.id
				""", String.class)).containsExactlyInAnyOrder("Banana", "Banana", "Pasta", "Spaghetti");
	}

}
