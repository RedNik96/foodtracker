package de.nikdev.foodtracker.adapter.out.persistence.core;

import java.util.Set;
import java.util.UUID;

import de.nikdev.foodtracker.TestcontainersConfiguration;
import de.nikdev.foodtracker.domain.core.Article;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import static de.nikdev.foodtracker.domain.core.ArticleTestBuilder.anArticle;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@DataJdbcTest
@Import({ TestcontainersConfiguration.class, ArticlePersistenceAdapter.class })
@Sql("/sql/article/banana_with_two_products.sql")
class ArticlePersistenceAdapterTest {

	private static final UUID CHIQUITA_BANANA = UUID.fromString("33333333-3333-3333-3333-333333333333");

	private static final UUID DOLE_BANANA = UUID.fromString("44444444-4444-4444-4444-444444444444");

	private static final UUID SKYR = UUID.fromString("55555555-5555-5555-5555-555555555555");

	private static final Article BANANA = new Article(UUID.fromString("66666666-6666-6666-6666-666666666666"),
			"Banana", Set.of(CHIQUITA_BANANA, DOLE_BANANA));

	@Autowired
	private ArticlePersistenceAdapter adapter;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void findsExistingArticleWithItsProducts() {
		assertThat(adapter.findById(BANANA.id())).contains(BANANA);
	}

	@Test
	void unknownIdReturnsEmpty() {
		assertThat(adapter.findById(UUID.randomUUID())).isEmpty();
	}

	@Test
	void createdArticleWithoutProductsCanBeReadBack() {
		Article article = anArticle().build();

		assertThat(adapter.create(article)).isEqualTo(article);
		assertThat(adapter.findById(article.id())).contains(article);
	}

	@Test
	void createdArticleWithProductsCanBeReadBack() {
		Article article = anArticle().withProductIds(SKYR, CHIQUITA_BANANA).build();

		assertThat(adapter.create(article)).isEqualTo(article);
		assertThat(adapter.findById(article.id())).contains(article);
	}

	@Test
	void findsAllArticlesOfAProductSortedByName() {
		Article fruit = anArticle().withName("Fruit").withProductIds(CHIQUITA_BANANA).build();
		Article apple = anArticle().withName("Apple substitute").withProductIds(CHIQUITA_BANANA).build();
		adapter.create(fruit);
		adapter.create(apple);

		assertThat(adapter.findByProductId(CHIQUITA_BANANA)).containsExactly(apple, BANANA, fruit);
	}

	@Test
	void productWithoutArticlesReturnsNoArticles() {
		assertThat(adapter.findByProductId(SKYR)).isEmpty();
	}

	@Test
	void databaseFillsInTimestamps() {
		Article article = anArticle().build();

		adapter.create(article);

		assertThat(jdbcTemplate.queryForMap("SELECT created_at, updated_at FROM articles WHERE id = ?", article.id()))
			.hasSize(2)
			.doesNotContainValue(null);
	}

	@Test
	void databaseFillsInTimestampOfProductLinks() {
		Article article = anArticle().withProductIds(SKYR).build();

		adapter.create(article);

		assertThat(jdbcTemplate.queryForObject("SELECT created_at = now() FROM article_products WHERE article_id = ?",
				Boolean.class, article.id()))
			.isTrue();
	}

	@Test
	void databaseRefreshesUpdatedAtOnUpdate() {
		UUID id = UUID.randomUUID();
		jdbcTemplate.update("""
				INSERT INTO articles (id, name, created_at, updated_at)
				VALUES (?, 'Apple', '2026-01-01T12:00:00Z', '2026-01-01T12:00:00Z')
				""", id);

		jdbcTemplate.update("UPDATE articles SET name = 'Renamed' WHERE id = ?", id);

		assertThat(jdbcTemplate.queryForObject("""
				SELECT created_at = '2026-01-01T12:00:00Z' AND updated_at = now()
				FROM articles WHERE id = ?
				""", Boolean.class, id)).isTrue();
	}

	@Test
	void databaseRejectsNameThatDiffersOnlyInCase() {
		Article article = anArticle().withName("banana").build();

		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> adapter.create(article))
			.withMessageContaining("articles_name_key");
	}

	@Test
	void databaseRejectsUnknownProduct() {
		Article article = anArticle().withProductIds(UUID.randomUUID()).build();

		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> adapter.create(article))
			.withMessageContaining("article_products_product_id_fkey");
	}

}
