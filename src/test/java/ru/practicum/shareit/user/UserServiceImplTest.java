package ru.practicum.shareit.user;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserDto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

	@Mock
	private UserStorage userStorage;

	@InjectMocks
	private UserServiceImpl userService;

	private User user;

	@BeforeEach
	void setUp() {
		user = newUser(1L, "Иван", "ivan@mail.ru");
	}

	@Test
	void create_savesAndReturnsDto() {
		UserDto userDto = new UserDto(null, "Иван", "ivan@mail.ru");
		when(userStorage.create(any(User.class))).thenReturn(user);

		UserDto result = userService.create(userDto);

		assertThat(result).isEqualTo(new UserDto(1L, "Иван", "ivan@mail.ru"));
		ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
		verify(userStorage).create(captor.capture());
		assertThat(captor.getValue()).isEqualTo(newUser(null, "Иван", "ivan@mail.ru"));
	}

	@Test
	void create_throwsConflictOnDuplicateEmail() {
		when(userStorage.findByEmail("ivan@mail.ru")).thenReturn(Optional.of(user));

		assertThatThrownBy(() -> userService.create(new UserDto(null, "Пётр", "ivan@mail.ru")))
				.isInstanceOf(ConflictException.class);

		verify(userStorage, never()).create(any());
	}

	@Test
	void update_changesNameAndEmail() {
		when(userStorage.getById(1L)).thenReturn(Optional.of(user));
		when(userStorage.update(any(User.class))).thenReturn(user);

		UserDto result = userService.update(1L, new UserDto(null, "Пётр", "petr@mail.ru"));

		assertThat(result).isEqualTo(new UserDto(1L, "Пётр", "petr@mail.ru"));
	}

	@Test
	void update_changesOnlyName() {
		when(userStorage.getById(1L)).thenReturn(Optional.of(user));
		when(userStorage.update(any(User.class))).thenReturn(user);

		UserDto result = userService.update(1L, new UserDto(null, "Пётр", null));

		assertThat(result).isEqualTo(new UserDto(1L, "Пётр", "ivan@mail.ru"));
		verify(userStorage, never()).findByEmail(any());
	}

	@Test
	void update_changesOnlyEmail() {
		when(userStorage.getById(1L)).thenReturn(Optional.of(user));
		when(userStorage.update(any(User.class))).thenReturn(user);

		UserDto result = userService.update(1L, new UserDto(null, null, "petr@mail.ru"));

		assertThat(result).isEqualTo(new UserDto(1L, "Иван", "petr@mail.ru"));
	}

	@Test
	void update_keepsOwnEmail() {
		when(userStorage.getById(1L)).thenReturn(Optional.of(user));
		when(userStorage.update(any(User.class))).thenReturn(user);

		UserDto result = userService.update(1L, new UserDto(null, null, "ivan@mail.ru"));

		assertThat(result).isEqualTo(new UserDto(1L, "Иван", "ivan@mail.ru"));
		verify(userStorage, never()).findByEmail(any());
	}

	@Test
	void update_throwsConflictOnDuplicateEmail() {
		when(userStorage.getById(1L)).thenReturn(Optional.of(user));
		when(userStorage.findByEmail("petr@mail.ru"))
				.thenReturn(Optional.of(newUser(2L, "Пётр", "petr@mail.ru")));

		assertThatThrownBy(() -> userService.update(1L, new UserDto(null, null, "petr@mail.ru")))
				.isInstanceOf(ConflictException.class);

		assertThat(user.getEmail()).isEqualTo("ivan@mail.ru");
		verify(userStorage, never()).update(any());
	}

	@Test
	void update_throwsNotFoundIfMissing() {
		when(userStorage.getById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> userService.update(99L, new UserDto(null, "Пётр", null)))
				.isInstanceOf(NotFoundException.class);

		verify(userStorage, never()).update(any());
	}

	@Test
	void getUserById_returnsDto() {
		when(userStorage.getById(1L)).thenReturn(Optional.of(user));

		UserDto result = userService.getUserById(1L);

		assertThat(result).isEqualTo(new UserDto(1L, "Иван", "ivan@mail.ru"));
	}

	@Test
	void getUserById_throwsNotFoundIfMissing() {
		when(userStorage.getById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> userService.getUserById(99L))
				.isInstanceOf(NotFoundException.class);
	}

	@Test
	void getAll_returnsDtos() {
		when(userStorage.getAll()).thenReturn(List.of(user, newUser(2L, "Пётр", "petr@mail.ru")));

		List<UserDto> result = userService.getAll();

		assertThat(result).containsExactly(
				new UserDto(1L, "Иван", "ivan@mail.ru"),
				new UserDto(2L, "Пётр", "petr@mail.ru")
		);
	}

	@Test
	void getAll_returnsEmptyList() {
		when(userStorage.getAll()).thenReturn(List.of());

		List<UserDto> result = userService.getAll();

		assertThat(result).isEmpty();
	}

	@Test
	void delete_deletesUser() {
		when(userStorage.getById(1L)).thenReturn(Optional.of(user));

		userService.delete(1L);

		verify(userStorage).delete(1L);
	}

	@Test
	void delete_throwsNotFoundIfMissing() {
		when(userStorage.getById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> userService.delete(99L))
				.isInstanceOf(NotFoundException.class);

		verify(userStorage, never()).delete(any());
	}

	private User newUser(Long id, String name, String email) {
		User user = new User();
		user.setId(id);
		user.setName(name);
		user.setEmail(email);
		return user;
	}

}
