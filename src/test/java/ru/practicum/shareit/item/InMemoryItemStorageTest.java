package ru.practicum.shareit.item;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryItemStorageTest {

	private ItemStorage itemStorage;
	private User owner;
	private Item item;

	@BeforeEach
	void setUp() {
		itemStorage = new InMemoryItemStorage();
		owner = newUser(1L, "Иван", "ivan@mail.ru");
		item = newItem("Отвертка", "Аккумуляторная отвертка", true, owner);
	}

	@Test
	void create_assignsIdsFromOne() {
		Item first = itemStorage.create(item);
		Item second = itemStorage.create(newItem("Дрель", "Простая дрель", true, owner));

		assertThat(first.getId()).isEqualTo(1L);
		assertThat(second.getId()).isEqualTo(2L);
	}

	@Test
	void create_storesItem() {
		itemStorage.create(item);

		assertThat(itemStorage.getById(1L)).contains(item);
	}

	@Test
	void getById_emptyIfMissing() {
		Optional<Item> result = itemStorage.getById(99L);

		assertThat(result).isEmpty();
	}

	@Test
	void update_replacesItem() {
		itemStorage.create(item);
		Item updated = newItem("Отвертка шлицевая", "Простая отвертка", false, owner);
		updated.setId(1L);

		Item result = itemStorage.update(updated);

		assertThat(result).isEqualTo(updated);
		assertThat(itemStorage.getById(1L)).contains(updated);
	}

	@Test
	void getByOwner_returnsOnlyOwnersItems() {
		itemStorage.create(item);
		User otherOwner = newUser(2L, "Пётр", "petr@mail.ru");
		itemStorage.create(newItem("Дрель", "Простая дрель", true, otherOwner));

		List<Item> result = itemStorage.getByOwner(1L);

		assertThat(result).containsExactly(item);
	}

	@Test
	void getByOwner_emptyIfNoItems() {
		itemStorage.create(item);

		List<Item> result = itemStorage.getByOwner(2L);

		assertThat(result).isEmpty();
	}

	@Test
	void search_findsByNameIgnoreCase() {
		itemStorage.create(item);

		List<Item> result = itemStorage.search("ОТВЕРТКА");

		assertThat(result).containsExactly(item);
	}

	@Test
	void search_findsByDescriptionIgnoreCase() {
		Item drill = itemStorage.create(newItem("Дрель", "Простая дрель", true, owner));

		List<Item> result = itemStorage.search("ПРОСТАЯ");

		assertThat(result).containsExactly(drill);
	}

	@Test
	void search_emptyIfNoMatch() {
		itemStorage.create(item);

		List<Item> result = itemStorage.search("молоток");

		assertThat(result).isEmpty();
	}

	private User newUser(Long id, String name, String email) {
		User user = new User();
		user.setId(id);
		user.setName(name);
		user.setEmail(email);
		return user;
	}

	private Item newItem(String name, String description, boolean available, User owner) {
		Item item = new Item();
		item.setName(name);
		item.setDescription(description);
		item.setAvailable(available);
		item.setOwner(owner);
		return item;
	}

}
