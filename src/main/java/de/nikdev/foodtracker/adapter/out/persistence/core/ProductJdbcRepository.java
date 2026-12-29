package de.nikdev.foodtracker.adapter.out.persistence.core;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.repository.Repository;

interface ProductJdbcRepository extends Repository<ProductEntity, UUID> {

	Optional<ProductEntity> findById(UUID id);

}
