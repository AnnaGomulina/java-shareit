package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;

import ru.practicum.shareit.user.dto.UserDto;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

	@Test
	void toUserDto_copiesAllFields() {
		User user = newUser(1L, "Иван", "ivan@mail.ru");

		UserDto userDto = UserMapper.toUserDto(user);

		assertThat(userDto).isEqualTo(new UserDto(1L, "Иван", "ivan@mail.ru"));
	}

	@Test
	void toUser_copiesFieldsWithoutId() {
		UserDto userDto = new UserDto(1L, "Иван", "ivan@mail.ru");

		User user = UserMapper.toUser(userDto);

		assertThat(user.getId()).isNull();
		assertThat(user.getName()).isEqualTo("Иван");
		assertThat(user.getEmail()).isEqualTo("ivan@mail.ru");
	}

	private User newUser(Long id, String name, String email) {
		User user = new User();
		user.setId(id);
		user.setName(name);
		user.setEmail(email);
		return user;
	}

}
