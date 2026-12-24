package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;

import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequest;

import static org.assertj.core.api.Assertions.assertThat;

class ItemMapperTest {

	@Test
	void toItemDto_copiesAllFields() {
		Item item = newItem("Отвертка", "Аккумуляторная отвертка", true);
		item.setRequest(newRequest(5L));

		ItemDto itemDto = ItemMapper.toItemDto(item);

		assertThat(itemDto).isEqualTo(new ItemDto(null, "Отвертка", "Аккумуляторная отвертка", true, 5L));
	}

	@Test
	void toItemDto_leavesRequestIdNull() {
		Item item = newItem("Отвертка", "Аккумуляторная отвертка", true);

		ItemDto itemDto = ItemMapper.toItemDto(item);

		assertThat(itemDto).isEqualTo(new ItemDto(null, "Отвертка", "Аккумуляторная отвертка", true, null));
	}

	@Test
	void toItem_copiesFieldsWithoutId() {
		ItemDto itemDto = new ItemDto(9L, "Отвертка", "Аккумуляторная отвертка", false, 5L);

		Item item = ItemMapper.toItem(itemDto);

		assertThat(item.getId()).isNull();
		assertThat(item.getOwner()).isNull();
		assertThat(item.getRequest()).isNull();
		assertThat(item.getName()).isEqualTo("Отвертка");
		assertThat(item.getDescription()).isEqualTo("Аккумуляторная отвертка");
		assertThat(item.isAvailable()).isFalse();
	}

	private Item newItem(String name, String description, boolean available) {
		Item item = new Item();
		item.setName(name);
		item.setDescription(description);
		item.setAvailable(available);
		return item;
	}

	private ItemRequest newRequest(Long id) {
		ItemRequest request = new ItemRequest();
		request.setId(id);
		return request;
	}

}
