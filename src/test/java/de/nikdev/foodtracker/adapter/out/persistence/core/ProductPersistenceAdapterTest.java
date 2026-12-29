package de.nikdev.foodtracker.adapter.out.persistence.core;

import java.math.BigDecimal;
import java.util.UUID;

import de.nikdev.foodtracker.TestcontainersConfiguration;
import de.nikdev.foodtracker.domain.core.Product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import static de.nikdev.foodtracker.domain.core.ProductTestBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@DataJdbcTest
@Import({ TestcontainersConfiguration.class, ProductPersistenceAdapter.class })
class ProductPersistenceAdapterTest {

	@Autowired
	private ProductPersistenceAdapter adapter;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	@Sql("/sql/product/skyr.sql")
	void findsExistingProduct() {
		UUID id = UUID.fromString("11111111-1111-1111-1111-111111111111");

		assertThat(adapter.findById(id)).contains(new Product(id, "Skyr", "Arla", new BigDecimal("63.00"),
				new BigDecimal("11.00"), new BigDecimal("4.00"), new BigDecimal("0.20")));
	}

	@Test
	@Sql("/sql/product/banana_without_brand.sql")
	void findsExistingProductWithoutBrand() {
		UUID id = UUID.fromString("22222222-2222-2222-2222-222222222222");

		assertThat(adapter.findById(id)).contains(new Product(id, "Banana", null, new BigDecimal("89.00"),
				new BigDecimal("1.10"), new BigDecimal("22.80"), new BigDecimal("0.30")));
	}

	@Test
	void unknownIdReturnsEmpty() {
		assertThat(adapter.findById(UUID.randomUUID())).isEmpty();
	}

	@Test
	void createdProductCanBeReadBack() {
		Product product = aProduct().build();

		assertThat(adapter.create(product)).isEqualTo(product);
		assertThat(adapter.findById(product.id())).contains(product);
	}

	@Test
	void createdProductWithoutBrandCanBeReadBack() {
		Product product = aProduct().withName("Banana").withoutBrand().build();

		adapter.create(product);

		assertThat(adapter.findById(product.id())).contains(product);
	}

	@Test
	void databaseFillsInTimestamps() {
		Product product = aProduct().build();

		adapter.create(product);

		assertThat(jdbcTemplate.queryForMap("SELECT created_at, updated_at FROM products WHERE id = ?", product.id()))
			.hasSize(2)
			.doesNotContainValue(null);
	}

	@Test
	void databaseRefreshesUpdatedAtOnUpdate() {
		UUID id = UUID.randomUUID();
		jdbcTemplate.update("""
				INSERT INTO products (id, name, calories_per_100g, protein_per_100g, carbohydrates_per_100g, fat_per_100g, created_at, updated_at)
				VALUES (?, 'Skyr', 63, 11, 4, 0.2, '2026-01-01T12:00:00Z', '2026-01-01T12:00:00Z')
				""", id);

		jdbcTemplate.update("UPDATE products SET name = 'Renamed' WHERE id = ?", id);

		assertThat(jdbcTemplate.queryForObject("""
				SELECT created_at = '2026-01-01T12:00:00Z' AND updated_at = now()
				FROM products WHERE id = ?
				""", Boolean.class, id)).isTrue();
	}

	@Test
	void databaseRejectsNegativeNutritionValue() {
		Product product = aProduct().withCaloriesPer100g("-1.00").build();

		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> adapter.create(product))
			.withMessageContaining("calories_per_100g");
	}

}
