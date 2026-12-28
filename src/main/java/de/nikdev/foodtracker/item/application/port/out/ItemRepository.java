package de.nikdev.foodtracker.item.application.port.out;

import java.util.Optional;
import java.util.UUID;

import de.nikdev.foodtracker.item.domain.Item;

public interface ItemRepository {

	Item create(Item item);

	Optional<Item> findById(UUID id);

}
