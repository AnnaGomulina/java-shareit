package ru.practicum.shareit.exception;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorHandlerTest {

	private final ErrorHandler errorHandler = new ErrorHandler();

	@Test
	void handleNotFound_returns404() {
		ResponseEntity<Map<String, String>> response =
				errorHandler.handleNotFound(new NotFoundException("Не найдено"));

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
		assertThat(response.getBody()).containsEntry("error", "Не найдено");
	}

	@Test
	void handleForbidden_returns403() {
		ResponseEntity<Map<String, String>> response =
				errorHandler.handleForbidden(new ForbiddenException("Не владеет"));

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
		assertThat(response.getBody()).containsEntry("error", "Не владеет");
	}

	@Test
	void handleConflict_returns409() {
		ResponseEntity<Map<String, String>> response =
				errorHandler.handleConflict(new ConflictException("Уже используется"));

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
		assertThat(response.getBody()).containsEntry("error", "Уже используется");
	}

	@Test
	void handleValidation_returns400() {
		ResponseEntity<Map<String, String>> response =
				errorHandler.handleValidation(new ValidationException("Некорректные данные"));

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(response.getBody()).containsEntry("error", "Некорректные данные");
	}

}
