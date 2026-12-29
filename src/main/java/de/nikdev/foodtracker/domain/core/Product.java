package de.nikdev.foodtracker.domain.core;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * A food in the catalogue. Calories are in kcal, the other nutrition values in grams.
 *
 * @param brand the brand, or {@code null} for unbranded food
 */
public record Product(
		UUID id,
		String name,
		String brand,
		BigDecimal caloriesPer100g,
		BigDecimal proteinPer100g,
		BigDecimal carbohydratesPer100g,
		BigDecimal fatPer100g) {
}
