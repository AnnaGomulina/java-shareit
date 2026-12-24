package ru.practicum.shareit.item;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Component;

import ru.practicum.shareit.item.model.Item;

@Component
public class InMemoryItemStorage implements ItemStorage {

	private final Map<Long, Item> items = new HashMap<>();
	private final AtomicLong idGenerator = new AtomicLong();

	@Override
	public Item create(Item item) {
		item.setId(idGenerator.incrementAndGet());
		items.put(item.getId(), item);
		return item;
	}

	@Override
	public Item update(Item item) {
		items.put(item.getId(), item);
		return item;
	}

	@Override
	public Optional<Item> getById(Long id) {
		return Optional.ofNullable(items.get(id));
	}

	@Override
	public List<Item> getByOwner(Long ownerId) {
		return items.values().stream()
				.filter(item -> item.getOwner().getId().equals(ownerId))
				.toList();
	}

	@Override
	public List<Item> search(String text) {
		String lowerText = text.toLowerCase(Locale.ROOT);
		return items.values().stream()
				.filter(item -> item.getName().toLowerCase(Locale.ROOT).contains(lowerText)
						|| item.getDescription().toLowerCase(Locale.ROOT).contains(lowerText))
				.toList();
	}

}
