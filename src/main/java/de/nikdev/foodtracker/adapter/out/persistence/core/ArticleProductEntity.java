package de.nikdev.foodtracker.adapter.out.persistence.core;

import java.util.UUID;

import org.springframework.data.relational.core.mapping.Table;

/** A row of the link between an article and a product. */
@Table("article_products")
record ArticleProductEntity(UUID productId) {
}
