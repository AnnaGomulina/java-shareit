package ru.practicum.shareit.user;

import java.util.List;

import ru.practicum.shareit.user.dto.UserDto;

public interface UserService {

	UserDto create(UserDto userDto);

	UserDto update(Long id, UserDto userDto);

	UserDto getUserById(Long id);

	List<UserDto> getAll();

	void delete(Long id);

}
