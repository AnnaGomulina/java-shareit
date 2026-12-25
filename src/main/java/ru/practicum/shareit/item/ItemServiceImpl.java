package ru.practicum.shareit.item;

import java.util.List;

import org.springframework.stereotype.Service;

import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserStorage;

@Service
public class ItemServiceImpl implements ItemService {

	private final ItemStorage itemStorage;
	private final UserStorage userStorage;

	public ItemServiceImpl(ItemStorage itemStorage, UserStorage userStorage) {
		this.itemStorage = itemStorage;
		this.userStorage = userStorage;
	}

	@Override
	public ItemDto create(Long userId, ItemDto itemDto) {
		Item item = ItemMapper.toItem(itemDto);
		item.setOwner(getUserOrThrow(userId));
		return ItemMapper.toItemDto(itemStorage.create(item));
	}

	@Override
	public ItemDto update(Long userId, Long itemId, ItemDto itemDto) {
		getUserOrThrow(userId);
		Item item = getItemOrThrow(itemId);
		if (!item.getOwner().getId().equals(userId)) {
			throw new ForbiddenException("Пользователь с id=" + userId + " не владеет вещью с id=" + itemId);
		}
		if (itemDto.getName() != null) {
			item.setName(itemDto.getName());
		}
		if (itemDto.getDescription() != null) {
			item.setDescription(itemDto.getDescription());
		}
		if (itemDto.getAvailable() != null) {
			item.setAvailable(itemDto.getAvailable());
		}
		return ItemMapper.toItemDto(itemStorage.update(item));
	}

	@Override
	public ItemDto getItemById(Long itemId) {
		return ItemMapper.toItemDto(getItemOrThrow(itemId));
	}

	@Override
	public List<ItemDto> getItemsByOwner(Long userId) {
		getUserOrThrow(userId);
		return itemStorage.getByOwner(userId).stream()
				.map(ItemMapper::toItemDto)
				.toList();
	}

	@Override
	public List<ItemDto> search(String text) {
		if (text.isBlank()) {
			return List.of();
		}
		return itemStorage.search(text).stream()
				.filter(Item::isAvailable)
				.map(ItemMapper::toItemDto)
				.toList();
	}

	private Item getItemOrThrow(Long itemId) {
		return itemStorage.getById(itemId)
				.orElseThrow(() -> new NotFoundException("Вещь с id=" + itemId + " не найдена"));
	}

	private User getUserOrThrow(Long userId) {
		return userStorage.getById(userId)
				.orElseThrow(() -> new NotFoundException("Пользователь с id=" + userId + " не найден"));
	}

}
