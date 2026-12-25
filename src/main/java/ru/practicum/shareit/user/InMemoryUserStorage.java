package ru.practicum.shareit.user;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Component;

@Component
public class InMemoryUserStorage implements UserStorage {

	private final Map<Long, User> users = new HashMap<>();
	private final AtomicLong idGenerator = new AtomicLong();

	@Override
	public User create(User user) {
		user.setId(idGenerator.incrementAndGet());
		users.put(user.getId(), user);
		return user;
	}

	@Override
	public User update(User user) {
		users.put(user.getId(), user);
		return user;
	}

	@Override
	public Optional<User> getById(Long id) {
		return Optional.ofNullable(users.get(id));
	}

	@Override
	public List<User> getAll() {
		return new ArrayList<>(users.values());
	}

	@Override
	public void delete(Long id) {
		users.remove(id);
	}

	@Override
	public Optional<User> findByEmail(String email) {
		return users.values().stream()
				.filter(user -> user.getEmail().equals(email))
				.findFirst();
	}

}
