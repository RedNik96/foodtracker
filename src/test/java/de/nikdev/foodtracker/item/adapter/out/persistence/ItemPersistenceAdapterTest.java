package de.nikdev.foodtracker.item.adapter.out.persistence;

import java.math.BigDecimal;
import java.util.UUID;

import de.nikdev.foodtracker.TestcontainersConfiguration;
import de.nikdev.foodtracker.item.domain.Item;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@DataJdbcTest
@Import({ TestcontainersConfiguration.class, ItemPersistenceAdapter.class })
class ItemPersistenceAdapterTest {

	@Autowired
	private ItemPersistenceAdapter adapter;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void createdItemCanBeReadBack() {
		Item item = item("Skyr", "Arla", "63.00");

		assertThat(adapter.create(item)).isEqualTo(item);
		assertThat(adapter.findById(item.id())).contains(item);
	}

	@Test
	void itemWithoutBrandCanBeReadBack() {
		Item item = item("Banana", null, "89.00");

		adapter.create(item);

		assertThat(adapter.findById(item.id())).contains(item);
	}

	@Test
	void unknownIdReturnsEmpty() {
		assertThat(adapter.findById(UUID.randomUUID())).isEmpty();
	}

	@Test
	void databaseFillsInTimestamps() {
		Item item = item("Skyr", "Arla", "63.00");

		adapter.create(item);

		assertThat(jdbcTemplate.queryForMap("SELECT created_at, updated_at FROM items WHERE id = ?", item.id()))
			.hasSize(2)
			.doesNotContainValue(null);
	}

	@Test
	void databaseRejectsNegativeNutritionValue() {
		Item item = item("Antimatter", null, "-1.00");

		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> adapter.create(item))
			.withMessageContaining("calories_per_100g");
	}

	private static Item item(String name, String brand, String calories) {
		return new Item(UUID.randomUUID(), name, brand, new BigDecimal(calories), new BigDecimal("11.00"),
				new BigDecimal("4.00"), new BigDecimal("0.20"));
	}

}
