package ru.practicum.shareit.item;

import java.util.List;
import java.util.Optional;

import ru.practicum.shareit.item.model.Item;

public interface ItemStorage {

	Item create(Item item);

	Item update(Item item);

	Optional<Item> getById(Long id);

	List<Item> getByOwner(Long ownerId);

	List<Item> search(String text);

}
