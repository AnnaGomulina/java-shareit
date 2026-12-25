package ru.practicum.shareit.user;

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

import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserDto;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class)
class UserControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private UserService userService;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void create_returns201() throws Exception {
		UserDto userDto = new UserDto(null, "Иван", "ivan@mail.ru");
		when(userService.create(any(UserDto.class)))
				.thenReturn(new UserDto(1L, "Иван", "ivan@mail.ru"));

		ResultActions result = mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(userDto)));

		result.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Иван"))
				.andExpect(jsonPath("$.email").value("ivan@mail.ru"));

		verify(userService).create(userDto);
	}

	@Test
	void create_returns409OnDuplicateEmail() throws Exception {
		when(userService.create(any(UserDto.class)))
				.thenThrow(new ConflictException("Email ivan@mail.ru уже используется"));

		ResultActions result = mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new UserDto(null, "Пётр", "ivan@mail.ru"))));

		result.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("Email ivan@mail.ru уже используется"));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"{\"name\": \"Иван\"}",
			"{\"name\": \"Иван\", \"email\": \"user.com\"}",
			"{\"name\": \"\", \"email\": \"ivan@mail.ru\"}"
	})
	void create_returns400OnInvalidBody(String body) throws Exception {
		ResultActions result = mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body));

		result.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").exists());

		verify(userService, never()).create(any());
	}

	@Test
	void create_namesInvalidFieldsInError() throws Exception {
		ResultActions result = mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\": \"\", \"email\": \"user.com\"}"));

		result.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error", containsString("name")))
				.andExpect(jsonPath("$.error", containsString("email")));
	}

	@Test
	void update_returns200() throws Exception {
		UserDto userDto = new UserDto(null, "Пётр", "petr@mail.ru");
		when(userService.update(any(Long.class), any(UserDto.class)))
				.thenReturn(new UserDto(1L, "Пётр", "petr@mail.ru"));

		ResultActions result = mockMvc.perform(patch("/users/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(userDto)));

		result.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Пётр"))
				.andExpect(jsonPath("$.email").value("petr@mail.ru"));

		verify(userService).update(1L, userDto);
	}

	@Test
	void update_passesOnlyBodyFields() throws Exception {
		when(userService.update(any(Long.class), any(UserDto.class)))
				.thenReturn(new UserDto(1L, "Пётр", "ivan@mail.ru"));

		ResultActions result = mockMvc.perform(patch("/users/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\": \"Пётр\"}"));

		result.andExpect(status().isOk());

		verify(userService).update(1L, new UserDto(null, "Пётр", null));
	}

	@Test
	void getUserById_returnsUser() throws Exception {
		when(userService.getUserById(1L)).thenReturn(new UserDto(1L, "Иван", "ivan@mail.ru"));

		ResultActions result = mockMvc.perform(get("/users/1"));

		result.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Иван"))
				.andExpect(jsonPath("$.email").value("ivan@mail.ru"));
	}

	@Test
	void getUserById_returns404() throws Exception {
		when(userService.getUserById(99L))
				.thenThrow(new NotFoundException("Пользователь с id=99 не найден"));

		ResultActions result = mockMvc.perform(get("/users/99"));

		result.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Пользователь с id=99 не найден"));
	}

	@Test
	void getAll_returnsAll() throws Exception {
		when(userService.getAll()).thenReturn(List.of(
				new UserDto(1L, "Иван", "ivan@mail.ru"),
				new UserDto(2L, "Пётр", "petr@mail.ru")
		));

		ResultActions result = mockMvc.perform(get("/users"));

		result.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[1].id").value(2));
	}

	@Test
	void getAll_returnsEmptyList() throws Exception {
		ResultActions result = mockMvc.perform(get("/users"));

		result.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void delete_returns200() throws Exception {
		ResultActions result = mockMvc.perform(delete("/users/1"));

		result.andExpect(status().isOk())
				.andExpect(content().string(""));

		verify(userService).delete(1L);
	}

}
