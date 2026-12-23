package ru.practicum.shareit.user;

import java.util.List;

import org.springframework.stereotype.Service;

import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserDto;

@Service
public class UserServiceImpl implements UserService {

	private final UserStorage userStorage;

	public UserServiceImpl(UserStorage userStorage) {
		this.userStorage = userStorage;
	}

	@Override
	public UserDto create(UserDto userDto) {
		checkEmailIsUnique(userDto.getEmail());
		User user = UserMapper.toUser(userDto);
		return UserMapper.toUserDto(userStorage.create(user));
	}

	@Override
	public UserDto update(Long id, UserDto userDto) {
		User user = getUserOrThrow(id);
		if (userDto.getEmail() != null && !userDto.getEmail().equals(user.getEmail())) {
			checkEmailIsUnique(userDto.getEmail());
			user.setEmail(userDto.getEmail());
		}
		if (userDto.getName() != null) {
			user.setName(userDto.getName());
		}
		return UserMapper.toUserDto(userStorage.update(user));
	}

	@Override
	public UserDto getUserById(Long id) {
		return UserMapper.toUserDto(getUserOrThrow(id));
	}

	@Override
	public List<UserDto> getAll() {
		return userStorage.getAll().stream()
				.map(UserMapper::toUserDto)
				.toList();
	}

	@Override
	public void delete(Long id) {
		getUserOrThrow(id);
		userStorage.delete(id);
	}

	private User getUserOrThrow(Long id) {
		return userStorage.getById(id)
				.orElseThrow(() -> new NotFoundException("Пользователь с id=" + id + " не найден"));
	}

	private void checkEmailIsUnique(String email) {
		if (userStorage.findByEmail(email).isPresent()) {
			throw new ConflictException("Email " + email + " уже используется");
		}
	}

}
