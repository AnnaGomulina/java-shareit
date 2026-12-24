package ru.practicum.shareit.item;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ru.practicum.shareit.item.dto.ItemDto;

@Validated
@RestController
@RequestMapping("/items")
public class ItemController {

	private static final String USER_ID_HEADER = "X-Sharer-User-Id";

	private final ItemService itemService;

	public ItemController(ItemService itemService) {
		this.itemService = itemService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ItemDto create(@RequestHeader(USER_ID_HEADER) Long userId,
			@Valid @RequestBody ItemDto itemDto) {
		return itemService.create(userId, itemDto);
	}

	@PatchMapping("/{id}")
	public ItemDto update(@RequestHeader(USER_ID_HEADER) Long userId,
			@PathVariable Long id,
			@RequestBody ItemDto itemDto) {
		return itemService.update(userId, id, itemDto);
	}

	@GetMapping("/{id}")
	public ItemDto getItemById(@PathVariable Long id) {
		return itemService.getItemById(id);
	}

	@GetMapping
	public List<ItemDto> getItemsByOwner(@RequestHeader(USER_ID_HEADER) Long userId) {
		return itemService.getItemsByOwner(userId);
	}

	@GetMapping("/search")
	public List<ItemDto> search(@RequestParam(defaultValue = "") String text) {
		return itemService.search(text);
	}

}
