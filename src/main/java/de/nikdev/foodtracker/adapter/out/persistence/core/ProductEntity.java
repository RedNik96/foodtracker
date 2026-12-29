package de.nikdev.foodtracker.adapter.out.persistence.core;

import java.math.BigDecimal;
import java.util.UUID;

import de.nikdev.foodtracker.domain.core.Product;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("products")
record ProductEntity(
		@Id UUID id,
		String name,
		String brand,
		@Column("calories_per_100g") BigDecimal caloriesPer100g,
		@Column("protein_per_100g") BigDecimal proteinPer100g,
		@Column("carbohydrates_per_100g") BigDecimal carbohydratesPer100g,
		@Column("fat_per_100g") BigDecimal fatPer100g) {

	static ProductEntity fromDomain(Product product) {
		return new ProductEntity(product.id(), product.name(), product.brand(), product.caloriesPer100g(),
				product.proteinPer100g(), product.carbohydratesPer100g(), product.fatPer100g());
	}

	Product toDomain() {
		return new Product(id, name, brand, caloriesPer100g, proteinPer100g, carbohydratesPer100g, fatPer100g);
	}

}
