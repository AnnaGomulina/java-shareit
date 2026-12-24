package ru.practicum.shareit.item;

import java.util.List;

import ru.practicum.shareit.item.dto.ItemDto;

public interface ItemService {

	ItemDto create(Long userId, ItemDto itemDto);

	ItemDto update(Long userId, Long itemId, ItemDto itemDto);

	ItemDto getItemById(Long itemId);

	List<ItemDto> getItemsByOwner(Long userId);

	List<ItemDto> search(String text);

}
