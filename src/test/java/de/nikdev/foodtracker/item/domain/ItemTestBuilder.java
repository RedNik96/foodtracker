package de.nikdev.foodtracker.item.domain;

import java.math.BigDecimal;
import java.util.UUID;

/** Builds valid items for tests, so that a test only states the values it cares about. */
public final class ItemTestBuilder {

	private final UUID id = UUID.randomUUID();

	private String name = "Skyr";

	private String brand = "Arla";

	private BigDecimal caloriesPer100g = new BigDecimal("63.00");

	private ItemTestBuilder() {
	}

	public static ItemTestBuilder anItem() {
		return new ItemTestBuilder();
	}

	public ItemTestBuilder withName(String name) {
		this.name = name;
		return this;
	}

	public ItemTestBuilder withBrand(String brand) {
		this.brand = brand;
		return this;
	}

	public ItemTestBuilder withoutBrand() {
		return withBrand(null);
	}

	public ItemTestBuilder withCaloriesPer100g(String caloriesPer100g) {
		this.caloriesPer100g = new BigDecimal(caloriesPer100g);
		return this;
	}

	public Item build() {
		return new Item(id, name, brand, caloriesPer100g, new BigDecimal("11.00"), new BigDecimal("4.00"),
				new BigDecimal("0.20"));
	}

}
