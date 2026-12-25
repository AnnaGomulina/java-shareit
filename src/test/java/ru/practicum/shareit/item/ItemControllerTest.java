package ru.practicum.shareit.item;

import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.ItemDto;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ItemController.class)
class ItemControllerTest {

	private static final String USER_ID_HEADER = "X-Sharer-User-Id";

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private ItemService itemService;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void create_returns201() throws Exception {
		ItemDto itemDto = new ItemDto(null, "Отвертка", "Аккумуляторная отвертка", true, null);
		when(itemService.create(any(Long.class), any(ItemDto.class)))
				.thenReturn(new ItemDto(1L, "Отвертка", "Аккумуляторная отвертка", true, null));

		ResultActions result = mockMvc.perform(post("/items")
				.header(USER_ID_HEADER, 1)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(itemDto)));

		result.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Отвертка"))
				.andExpect(jsonPath("$.description").value("Аккумуляторная отвертка"))
				.andExpect(jsonPath("$.available").value(true));

		verify(itemService).create(1L, itemDto);
	}

	@Test
	void create_returns400WithoutHeader() throws Exception {
		ResultActions result = mockMvc.perform(post("/items")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(validItemDto())));

		result.andExpect(status().isBadRequest());

		verify(itemService, never()).create(any(), any());
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"{\"name\": \"\", \"description\": \"Аккумуляторная отвертка\", \"available\": true}",
			"{\"name\": \"Отвертка\", \"available\": true}",
			"{\"name\": \"Отвертка\", \"description\": \"Аккумуляторная отвертка\"}"
	})
	void create_returns400OnInvalidBody(String body) throws Exception {
		ResultActions result = mockMvc.perform(post("/items")
				.header(USER_ID_HEADER, 1)
				.contentType(MediaType.APPLICATION_JSON)
				.content(body));

		result.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").exists());

		verify(itemService, never()).create(any(), any());
	}

	@Test
	void update_returns200() throws Exception {
		ItemDto itemDto = new ItemDto(null, "Шуруповёрт", "Аккумуляторный шуруповёрт", false, null);
		when(itemService.update(any(Long.class), any(Long.class), any(ItemDto.class)))
				.thenReturn(new ItemDto(1L, "Шуруповёрт", "Аккумуляторный шуруповёрт", false, null));

		ResultActions result = mockMvc.perform(patch("/items/1")
				.header(USER_ID_HEADER, 1)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(itemDto)));

		result.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Шуруповёрт"))
				.andExpect(jsonPath("$.available").value(false));

		verify(itemService).update(1L, 1L, itemDto);
	}

	@Test
	void update_passesOnlyBodyFields() throws Exception {
		when(itemService.update(any(Long.class), any(Long.class), any(ItemDto.class)))
				.thenReturn(new ItemDto(1L, "Отвертка", "Аккумуляторная отвертка", false, null));

		ResultActions result = mockMvc.perform(patch("/items/1")
				.header(USER_ID_HEADER, 1)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"available\": false}"));

		result.andExpect(status().isOk());

		verify(itemService).update(1L, 1L, new ItemDto(null, null, null, false, null));
	}

	@Test
	void update_returns400WithoutHeader() throws Exception {
		ResultActions result = mockMvc.perform(patch("/items/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(validItemDto())));

		result.andExpect(status().isBadRequest());

		verify(itemService, never()).update(any(), any(), any());
	}

	@Test
	void update_returns404() throws Exception {
		when(itemService.update(any(Long.class), any(Long.class), any(ItemDto.class)))
				.thenThrow(new NotFoundException("Вещь с id=1 не найдена"));

		ResultActions result = mockMvc.perform(patch("/items/1")
				.header(USER_ID_HEADER, 1)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(validItemDto())));

		result.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Вещь с id=1 не найдена"));
	}

	@Test
	void update_returns403() throws Exception {
		when(itemService.update(any(Long.class), any(Long.class), any(ItemDto.class)))
				.thenThrow(new ForbiddenException("Пользователь с id=2 не владеет вещью с id=1"));

		ResultActions result = mockMvc.perform(patch("/items/1")
				.header(USER_ID_HEADER, 2)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(validItemDto())));

		result.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.error").value("Пользователь с id=2 не владеет вещью с id=1"));
	}

	@Test
	void getItemById_returnsItem() throws Exception {
		when(itemService.getItemById(1L))
				.thenReturn(new ItemDto(1L, "Отвертка", "Аккумуляторная отвертка", true, null));

		ResultActions result = mockMvc.perform(get("/items/1"));

		result.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Отвертка"))
				.andExpect(jsonPath("$.available").value(true));
	}

	@Test
	void getItemsByOwner_returnsItems() throws Exception {
		when(itemService.getItemsByOwner(1L)).thenReturn(List.of(
				new ItemDto(1L, "Отвертка", "Аккумуляторная отвертка", true, null),
				new ItemDto(2L, "Дрель", "Простая дрель", false, null)
		));

		ResultActions result = mockMvc.perform(get("/items").header(USER_ID_HEADER, 1));

		result.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[1].name").value("Дрель"));

		verify(itemService).getItemsByOwner(1L);
	}

	@Test
	void getItemsByOwner_returns400WithoutHeader() throws Exception {
		ResultActions result = mockMvc.perform(get("/items"));

		result.andExpect(status().isBadRequest());
	}

	@Test
	void search_returnsFoundItems() throws Exception {
		when(itemService.search("отвертка")).thenReturn(List.of(
				new ItemDto(1L, "Отвертка", "Аккумуляторная отвертка", true, null)
		));

		ResultActions result = mockMvc.perform(get("/items/search").param("text", "отвертка"));

		result.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(1));
	}

	@Test
	void search_usesEmptyTextIfNoParam() throws Exception {
		ResultActions result = mockMvc.perform(get("/items/search"));

		result.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		verify(itemService).search("");
	}

	private ItemDto validItemDto() {
		return new ItemDto(null, "Отвертка", "Аккумуляторная отвертка", true, null);
	}

}
