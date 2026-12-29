package de.nikdev.foodtracker.domain.core;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {

	Product create(Product product);

	Optional<Product> findById(UUID id);

}
