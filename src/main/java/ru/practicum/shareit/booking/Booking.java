package ru.practicum.shareit.booking;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Booking {

	Long id;
	LocalDateTime start;
	LocalDateTime end;
	Item item;
	User booker;
	BookingStatus status;

}
