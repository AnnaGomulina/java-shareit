package ru.practicum.shareit.user;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryUserStorageTest {

	private UserStorage userStorage;
	private User user;

	@BeforeEach
	void setUp() {
		userStorage = new InMemoryUserStorage();
		user = newUser("Иван", "ivan@mail.ru");
	}

	@Test
	void create_assignsIdsFromOne() {
		User first = userStorage.create(user);
		User second = userStorage.create(newUser("Пётр", "petr@mail.ru"));

		assertThat(first.getId()).isEqualTo(1L);
		assertThat(second.getId()).isEqualTo(2L);
	}

	@Test
	void create_storesUser() {
		userStorage.create(user);

		assertThat(userStorage.getById(1L)).contains(user);
	}

	@Test
	void getById_emptyIfMissing() {
		Optional<User> result = userStorage.getById(99L);

		assertThat(result).isEmpty();
	}

	@Test
	void getAll_returnsAllUsers() {
		userStorage.create(user);
		User second = userStorage.create(newUser("Пётр", "petr@mail.ru"));

		assertThat(userStorage.getAll()).containsExactlyInAnyOrder(user, second);
	}

	@Test
	void getAll_returnsCopy() {
		userStorage.create(user);

		List<User> users = userStorage.getAll();
		users.clear();

		assertThat(userStorage.getAll()).containsExactly(user);
	}

	@Test
	void update_replacesUser() {
		userStorage.create(user);
		User updated = newUser("Иван Петров", "ivan@mail.ru");
		updated.setId(1L);

		User result = userStorage.update(updated);

		assertThat(result).isEqualTo(updated);
		assertThat(userStorage.getById(1L)).contains(updated);
	}

	@Test
	void delete_removesUser() {
		userStorage.create(user);

		userStorage.delete(1L);

		assertThat(userStorage.getById(1L)).isEmpty();
		assertThat(userStorage.getAll()).isEmpty();
	}

	@Test
	void delete_ignoresMissingUser() {
		userStorage.delete(99L);

		assertThat(userStorage.getAll()).isEmpty();
	}

	@Test
	void findByEmail_findsUser() {
		userStorage.create(user);

		Optional<User> result = userStorage.findByEmail("ivan@mail.ru");

		assertThat(result).contains(user);
	}

	@Test
	void findByEmail_emptyIfMissing() {
		userStorage.create(user);

		Optional<User> result = userStorage.findByEmail("petr@mail.ru");

		assertThat(result).isEmpty();
	}

	private User newUser(String name, String email) {
		User user = new User();
		user.setName(name);
		user.setEmail(email);
		return user;
	}

}
