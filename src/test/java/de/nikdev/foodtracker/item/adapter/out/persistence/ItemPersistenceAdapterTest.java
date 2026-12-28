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
import org.springframework.test.context.jdbc.Sql;

import static de.nikdev.foodtracker.item.domain.ItemTestBuilder.anItem;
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
	@Sql("/sql/item/skyr.sql")
	void findsExistingItem() {
		UUID id = UUID.fromString("11111111-1111-1111-1111-111111111111");

		assertThat(adapter.findById(id)).contains(new Item(id, "Skyr", "Arla", new BigDecimal("63.00"),
				new BigDecimal("11.00"), new BigDecimal("4.00"), new BigDecimal("0.20")));
	}

	@Test
	@Sql("/sql/item/banana_without_brand.sql")
	void findsExistingItemWithoutBrand() {
		UUID id = UUID.fromString("22222222-2222-2222-2222-222222222222");

		assertThat(adapter.findById(id)).contains(new Item(id, "Banana", null, new BigDecimal("89.00"),
				new BigDecimal("1.10"), new BigDecimal("22.80"), new BigDecimal("0.30")));
	}

	@Test
	void unknownIdReturnsEmpty() {
		assertThat(adapter.findById(UUID.randomUUID())).isEmpty();
	}

	@Test
	void createdItemCanBeReadBack() {
		Item item = anItem().build();

		assertThat(adapter.create(item)).isEqualTo(item);
		assertThat(adapter.findById(item.id())).contains(item);
	}

	@Test
	void createdItemWithoutBrandCanBeReadBack() {
		Item item = anItem().withName("Banana").withoutBrand().build();

		adapter.create(item);

		assertThat(adapter.findById(item.id())).contains(item);
	}

	@Test
	void databaseFillsInTimestamps() {
		Item item = anItem().build();

		adapter.create(item);

		assertThat(jdbcTemplate.queryForMap("SELECT created_at, updated_at FROM items WHERE id = ?", item.id()))
			.hasSize(2)
			.doesNotContainValue(null);
	}

	@Test
	void databaseRejectsNegativeNutritionValue() {
		Item item = anItem().withCaloriesPer100g("-1.00").build();

		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> adapter.create(item))
			.withMessageContaining("calories_per_100g");
	}

}
