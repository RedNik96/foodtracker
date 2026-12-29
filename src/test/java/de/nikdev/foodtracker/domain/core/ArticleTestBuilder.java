package de.nikdev.foodtracker.domain.core;

import java.util.Set;
import java.util.UUID;

/** Builds valid articles for tests, so that a test only states the values it cares about. */
public final class ArticleTestBuilder {

	private final UUID id = UUID.randomUUID();

	private String name = "Skyr";

	private Set<UUID> productIds = Set.of();

	private ArticleTestBuilder() {
	}

	public static ArticleTestBuilder anArticle() {
		return new ArticleTestBuilder();
	}

	public ArticleTestBuilder withName(String name) {
		this.name = name;
		return this;
	}

	public ArticleTestBuilder withProductIds(UUID... productIds) {
		this.productIds = Set.of(productIds);
		return this;
	}

	public Article build() {
		return new Article(id, name, productIds);
	}

}
