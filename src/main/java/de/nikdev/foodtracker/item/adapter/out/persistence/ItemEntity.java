package de.nikdev.foodtracker.item.adapter.out.persistence;

import java.math.BigDecimal;
import java.util.UUID;

import de.nikdev.foodtracker.item.domain.Item;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("items")
record ItemEntity(
		@Id UUID id,
		String name,
		String brand,
		@Column("calories_per_100g") BigDecimal caloriesPer100g,
		@Column("protein_per_100g") BigDecimal proteinPer100g,
		@Column("carbohydrates_per_100g") BigDecimal carbohydratesPer100g,
		@Column("fat_per_100g") BigDecimal fatPer100g) {

	static ItemEntity fromDomain(Item item) {
		return new ItemEntity(item.id(), item.name(), item.brand(), item.caloriesPer100g(), item.proteinPer100g(),
				item.carbohydratesPer100g(), item.fatPer100g());
	}

	Item toDomain() {
		return new Item(id, name, brand, caloriesPer100g, proteinPer100g, carbohydratesPer100g, fatPer100g);
	}

}
