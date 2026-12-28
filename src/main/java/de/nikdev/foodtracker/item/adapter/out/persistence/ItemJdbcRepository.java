package de.nikdev.foodtracker.item.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.repository.Repository;

interface ItemJdbcRepository extends Repository<ItemEntity, UUID> {

	Optional<ItemEntity> findById(UUID id);

}
