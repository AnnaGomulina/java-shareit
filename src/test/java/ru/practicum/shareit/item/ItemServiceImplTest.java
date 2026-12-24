package ru.practicum.shareit.item;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserStorage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

	private static final Long USER_ID = 1L;
	private static final Long OTHER_USER_ID = 2L;
	private static final Long ITEM_ID = 1L;

	@Mock
	private ItemStorage itemStorage;

	@Mock
	private UserStorage userStorage;

	@InjectMocks
	private ItemServiceImpl itemService;

	private User owner;
	private Item item;

	@BeforeEach
	void setUp() {
		owner = newUser(USER_ID, "Иван", "ivan@mail.ru");
		item = newItem(ITEM_ID, "Отвертка", "Аккумуляторная отвертка", true, owner);
	}

	@Test
	void create_savesWithOwner() {
		when(userStorage.getById(USER_ID)).thenReturn(Optional.of(owner));
		when(itemStorage.create(any(Item.class))).thenReturn(item);

		ItemDto result = itemService.create(USER_ID, validItemDto());

		assertThat(result).isEqualTo(new ItemDto(ITEM_ID, "Отвертка", "Аккумуляторная отвертка", true, null));
		ArgumentCaptor<Item> captor = ArgumentCaptor.forClass(Item.class);
		verify(itemStorage).create(captor.capture());
		assertThat(captor.getValue()).isEqualTo(newItem(null, "Отвертка", "Аккумуляторная отвертка", true, owner));
	}

	@Test
	void create_throwsNotFoundIfUserMissing() {
		when(userStorage.getById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> itemService.create(99L, validItemDto()))
				.isInstanceOf(NotFoundException.class);

		verify(itemStorage, never()).create(any());
	}

	@Test
	void update_changesAllFields() {
		when(userStorage.getById(USER_ID)).thenReturn(Optional.of(owner));
		when(itemStorage.getById(ITEM_ID)).thenReturn(Optional.of(item));
		when(itemStorage.update(item)).thenReturn(item);

		ItemDto result = itemService.update(USER_ID, ITEM_ID,
				new ItemDto(null, "Дрель", "Аккумуляторная дрель", false, null));

		assertThat(result).isEqualTo(new ItemDto(ITEM_ID, "Дрель", "Аккумуляторная дрель", false, null));
	}

	@Test
	void update_changesOnlyName() {
		when(userStorage.getById(USER_ID)).thenReturn(Optional.of(owner));
		when(itemStorage.getById(ITEM_ID)).thenReturn(Optional.of(item));
		when(itemStorage.update(item)).thenReturn(item);

		ItemDto result = itemService.update(USER_ID, ITEM_ID,
				new ItemDto(null, "Шуруповёрт", null, null, null));

		assertThat(result).isEqualTo(new ItemDto(ITEM_ID, "Шуруповёрт", "Аккумуляторная отвертка", true, null));
	}

	@Test
	void update_changesOnlyAvailable() {
		when(userStorage.getById(USER_ID)).thenReturn(Optional.of(owner));
		when(itemStorage.getById(ITEM_ID)).thenReturn(Optional.of(item));
		when(itemStorage.update(item)).thenReturn(item);

		ItemDto result = itemService.update(USER_ID, ITEM_ID, new ItemDto(null, null, null, false, null));

		assertThat(result).isEqualTo(new ItemDto(ITEM_ID, "Отвертка", "Аккумуляторная отвертка", false, null));
	}

	@Test
	void update_throwsNotFoundIfUserMissing() {
		when(userStorage.getById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> itemService.update(99L, ITEM_ID, validItemDto()))
				.isInstanceOf(NotFoundException.class);

		verify(itemStorage, never()).update(any());
	}

	@Test
	void update_throwsNotFoundIfItemMissing() {
		when(userStorage.getById(USER_ID)).thenReturn(Optional.of(owner));
		when(itemStorage.getById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> itemService.update(USER_ID, 99L, validItemDto()))
				.isInstanceOf(NotFoundException.class);

		verify(itemStorage, never()).update(any());
	}

	@Test
	void update_throwsForbiddenIfNotOwner() {
		User otherUser = newUser(OTHER_USER_ID, "Пётр", "petr@mail.ru");
		when(userStorage.getById(OTHER_USER_ID)).thenReturn(Optional.of(otherUser));
		when(itemStorage.getById(ITEM_ID)).thenReturn(Optional.of(item));

		assertThatThrownBy(() -> itemService.update(OTHER_USER_ID, ITEM_ID, validItemDto()))
				.isInstanceOf(ForbiddenException.class);

		verify(itemStorage, never()).update(any());
	}

	@Test
	void getItemById_returnsDto() {
		when(itemStorage.getById(ITEM_ID)).thenReturn(Optional.of(item));

		ItemDto result = itemService.getItemById(ITEM_ID);

		assertThat(result).isEqualTo(new ItemDto(ITEM_ID, "Отвертка", "Аккумуляторная отвертка", true, null));
	}

	@Test
	void getItemById_throwsNotFoundIfMissing() {
		when(itemStorage.getById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> itemService.getItemById(99L))
				.isInstanceOf(NotFoundException.class);
	}

	@Test
	void getItemsByOwner_returnsItems() {
		when(userStorage.getById(USER_ID)).thenReturn(Optional.of(owner));
		when(itemStorage.getByOwner(USER_ID)).thenReturn(List.of(
				item,
				newItem(2L, "Дрель", "Простая дрель", false, owner)
		));

		List<ItemDto> result = itemService.getItemsByOwner(USER_ID);

		assertThat(result).containsExactly(
				new ItemDto(ITEM_ID, "Отвертка", "Аккумуляторная отвертка", true, null),
				new ItemDto(2L, "Дрель", "Простая дрель", false, null)
		);
	}

	@Test
	void getItemsByOwner_returnsEmptyList() {
		when(userStorage.getById(USER_ID)).thenReturn(Optional.of(owner));
		when(itemStorage.getByOwner(USER_ID)).thenReturn(List.of());

		List<ItemDto> result = itemService.getItemsByOwner(USER_ID);

		assertThat(result).isEmpty();
	}

	@Test
	void getItemsByOwner_throwsNotFoundIfMissing() {
		when(userStorage.getById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> itemService.getItemsByOwner(99L))
				.isInstanceOf(NotFoundException.class);

		verify(itemStorage, never()).getByOwner(any());
	}

	@Test
	void search_returnsOnlyAvailable() {
		when(itemStorage.search("аккумуляторная")).thenReturn(List.of(
				item,
				newItem(2L, "Дрель", "Аккумуляторная дрель", false, owner)
		));

		List<ItemDto> result = itemService.search("аккумуляторная");

		assertThat(result).containsExactly(
				new ItemDto(ITEM_ID, "Отвертка", "Аккумуляторная отвертка", true, null)
		);
	}

	@Test
	void search_returnsEmptyIfTextBlank() {
		List<ItemDto> result = itemService.search("   ");

		assertThat(result).isEmpty();
		verify(itemStorage, never()).search(any());
	}

	@Test
	void search_returnsEmptyIfNoMatch() {
		when(itemStorage.search("молоток")).thenReturn(List.of());

		List<ItemDto> result = itemService.search("молоток");

		assertThat(result).isEmpty();
	}

	private ItemDto validItemDto() {
		return new ItemDto(null, "Отвертка", "Аккумуляторная отвертка", true, null);
	}

	private User newUser(Long id, String name, String email) {
		User user = new User();
		user.setId(id);
		user.setName(name);
		user.setEmail(email);
		return user;
	}

	private Item newItem(Long id, String name, String description, boolean available, User owner) {
		Item item = new Item();
		item.setId(id);
		item.setName(name);
		item.setDescription(description);
		item.setAvailable(available);
		item.setOwner(owner);
		return item;
	}

}
