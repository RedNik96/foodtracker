package de.nikdev.foodtracker.domain.core;

import java.math.BigDecimal;
import java.util.UUID;

/** Builds valid products for tests, so that a test only states the values it cares about. */
public final class ProductTestBuilder {

	private final UUID id = UUID.randomUUID();

	private String name = "Skyr";

	private String brand = "Arla";

	private BigDecimal caloriesPer100g = new BigDecimal("63.00");

	private ProductTestBuilder() {
	}

	public static ProductTestBuilder aProduct() {
		return new ProductTestBuilder();
	}

	public ProductTestBuilder withName(String name) {
		this.name = name;
		return this;
	}

	public ProductTestBuilder withBrand(String brand) {
		this.brand = brand;
		return this;
	}

	public ProductTestBuilder withoutBrand() {
		return withBrand(null);
	}

	public ProductTestBuilder withCaloriesPer100g(String caloriesPer100g) {
		this.caloriesPer100g = new BigDecimal(caloriesPer100g);
		return this;
	}

	public Product build() {
		return new Product(id, name, brand, caloriesPer100g, new BigDecimal("11.00"), new BigDecimal("4.00"),
				new BigDecimal("0.20"));
	}

}
