package ru.practicum.shareit.booking;

import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.model.BookingState;

import java.util.List;

public interface BookingService {

    BookingDto addNewBooking(Long userId, BookingDto bookingDto);

    BookingDto editStatus(Long userId, Long bookingId, boolean approved);

    BookingDto getBookingById(Long userId, Long bookingId);

    List<BookingDto> getUserBookings(BookingState state, Long userId);

    List<BookingDto> getOwnerBookings(BookingState state, Long userId);
}
