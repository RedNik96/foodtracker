package de.nikdev.foodtracker.adapter.out.persistence.core;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import de.nikdev.foodtracker.domain.core.Article;
import de.nikdev.foodtracker.domain.core.ArticleRepository;

import org.springframework.data.jdbc.core.JdbcAggregateOperations;
import org.springframework.stereotype.Repository;

@Repository
class ArticlePersistenceAdapter implements ArticleRepository {

	private final JdbcAggregateOperations aggregateOperations;

	private final ArticleJdbcRepository jdbcRepository;

	ArticlePersistenceAdapter(JdbcAggregateOperations aggregateOperations, ArticleJdbcRepository jdbcRepository) {
		this.aggregateOperations = aggregateOperations;
		this.jdbcRepository = jdbcRepository;
	}

	@Override
	public Article create(Article article) {
		// The domain assigns the ID, so save() would take the article for an existing row and issue an UPDATE.
		return aggregateOperations.insert(ArticleEntity.fromDomain(article)).toDomain();
	}

	@Override
	public Optional<Article> findById(UUID id) {
		return jdbcRepository.findById(id).map(ArticleEntity::toDomain);
	}

	@Override
	public List<Article> findByProductId(UUID productId) {
		return jdbcRepository.findByProductId(productId).stream().map(ArticleEntity::toDomain).toList();
	}

}
