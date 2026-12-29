package de.nikdev.foodtracker.adapter.out.persistence.core;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

interface ArticleJdbcRepository extends Repository<ArticleEntity, UUID> {

	Optional<ArticleEntity> findById(UUID id);

	@Query("""
			SELECT a.id, a.name
			FROM articles a
			JOIN article_products ap ON ap.article_id = a.id
			WHERE ap.product_id = :productId
			ORDER BY a.name
			""")
	List<ArticleEntity> findByProductId(@Param("productId") UUID productId);

}
