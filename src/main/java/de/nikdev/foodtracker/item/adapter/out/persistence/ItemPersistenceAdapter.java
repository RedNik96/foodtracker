package de.nikdev.foodtracker.item.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;

import de.nikdev.foodtracker.item.application.port.out.ItemRepository;
import de.nikdev.foodtracker.item.domain.Item;

import org.springframework.data.jdbc.core.JdbcAggregateOperations;
import org.springframework.stereotype.Repository;

@Repository
class ItemPersistenceAdapter implements ItemRepository {

	private final JdbcAggregateOperations aggregateOperations;

	private final ItemJdbcRepository jdbcRepository;

	ItemPersistenceAdapter(JdbcAggregateOperations aggregateOperations, ItemJdbcRepository jdbcRepository) {
		this.aggregateOperations = aggregateOperations;
		this.jdbcRepository = jdbcRepository;
	}

	@Override
	public Item create(Item item) {
		// The domain assigns the ID, so save() would take the item for an existing row and issue an UPDATE.
		return aggregateOperations.insert(ItemEntity.fromDomain(item)).toDomain();
	}

	@Override
	public Optional<Item> findById(UUID id) {
		return jdbcRepository.findById(id).map(ItemEntity::toDomain);
	}

}
