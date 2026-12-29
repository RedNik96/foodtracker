package de.nikdev.foodtracker.domain.core;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ArticleRepository {

	Article create(Article article);

	Optional<Article> findById(UUID id);

	/** Returns the articles the product can fulfil, sorted by name. */
	List<Article> findByProductId(UUID productId);

}
