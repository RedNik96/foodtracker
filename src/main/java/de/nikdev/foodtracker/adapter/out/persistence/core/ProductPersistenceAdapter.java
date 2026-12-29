package de.nikdev.foodtracker.adapter.out.persistence.core;

import java.util.Optional;
import java.util.UUID;

import de.nikdev.foodtracker.domain.core.Product;
import de.nikdev.foodtracker.domain.core.ProductRepository;

import org.springframework.data.jdbc.core.JdbcAggregateOperations;
import org.springframework.stereotype.Repository;

@Repository
class ProductPersistenceAdapter implements ProductRepository {

	private final JdbcAggregateOperations aggregateOperations;

	private final ProductJdbcRepository jdbcRepository;

	ProductPersistenceAdapter(JdbcAggregateOperations aggregateOperations, ProductJdbcRepository jdbcRepository) {
		this.aggregateOperations = aggregateOperations;
		this.jdbcRepository = jdbcRepository;
	}

	@Override
	public Product create(Product product) {
		// The domain assigns the ID, so save() would take the product for an existing row and issue an UPDATE.
		return aggregateOperations.insert(ProductEntity.fromDomain(product)).toDomain();
	}

	@Override
	public Optional<Product> findById(UUID id) {
		return jdbcRepository.findById(id).map(ProductEntity::toDomain);
	}

}
