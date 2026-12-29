package de.nikdev.foodtracker.domain.core;

import java.util.Set;
import java.util.UUID;

/**
 * A food regardless of brand, such as "banana".
 *
 * @param productIds the products that can fulfil this article
 */
public record Article(UUID id, String name, Set<UUID> productIds) {

	public Article {
		productIds = Set.copyOf(productIds);
	}

}
