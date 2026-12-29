package de.nikdev.foodtracker.adapter.out.persistence.core;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import de.nikdev.foodtracker.domain.core.Article;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

@Table("articles")
record ArticleEntity(
		@Id UUID id,
		String name,
		@MappedCollection(idColumn = "article_id") Set<ArticleProductEntity> products) {

	static ArticleEntity fromDomain(Article article) {
		return new ArticleEntity(article.id(), article.name(),
				article.productIds().stream().map(ArticleProductEntity::new).collect(Collectors.toSet()));
	}

	Article toDomain() {
		return new Article(id, name,
				products.stream().map(ArticleProductEntity::productId).collect(Collectors.toSet()));
	}

}
