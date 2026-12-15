package ru.practicum.shareit.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.errorHandler.BadRequestException;
import ru.practicum.shareit.errorHandler.NotFoundException;
import ru.practicum.shareit.errorHandler.ValidationException;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingMapper;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingState;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.errorHandler.ForbiddenException;
import ru.practicum.shareit.item.ItemRep;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.UserRep;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;

import static ru.practicum.shareit.booking.model.BookingStatus.*;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRep bookingRep;
    private final UserRep userRep;
    private final ItemRep itemRep;

    @Override
    public BookingDto addNewBooking(Long userId, BookingDto bookingDto) {
        User user = userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (bookingDto.getItemId() == null) {
            throw new BadRequestException("Item id is not defined");
        }
        Item item = itemRep.findById(bookingDto.getItemId())
                .orElseThrow(() -> new NotFoundException("Item not found"));
        if (!Boolean.TRUE.equals(item.getAvailable())) {
            throw new BadRequestException("Item can not be booked");
        }
        if ((user.getId()).equals(item.getOwner().getId())) {
            throw new BadRequestException("Own item can not be booked");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = bookingDto.getStart();
        LocalDateTime end = bookingDto.getEnd();

        if (start == null) {
            throw new BadRequestException("Start is not defined");
        }
        if (end == null) {
            throw new BadRequestException("End is not defined");
        }
        if (start.isBefore(now)) {
            throw new BadRequestException("Start is in the past");
        }
        if (end.isBefore(now)) {
            throw new BadRequestException("End is in the past");
        }
        if (!start.isBefore(end)) {
            throw new BadRequestException("Start is not earlier than end");
        }
        Booking booking = BookingMapper.toBooking(bookingDto);
        booking.setStatus(WAITING);
        booking.setBooker(user);
        booking.setItem(item);
        Booking savedBooking = bookingRep.save(booking);
        return BookingMapper.toBookingDto(savedBooking);
    }

    @Override
    public BookingDto editStatus(Long userId, Long bookingId, boolean approved) {
        Booking booking = bookingRep.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));
        User owner = booking.getItem().getOwner();
        if (!owner.getId().equals(userId)) {
            throw new ForbiddenException("You are not the owner");
        }
        if (booking.getStatus() != WAITING) {
            throw new ValidationException("Already updated");
        }
        if (approved) {
            booking.setStatus(BookingStatus.APPROVED);
        } else {
            booking.setStatus(REJECTED);
        }
        Booking updatedBooking = bookingRep.save(booking);

        return BookingMapper.toBookingDto(updatedBooking);
    }

    @Override
    public BookingDto getBookingById(Long userId, Long bookingId) {
        User user = userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        Booking booking = bookingRep.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));
        boolean isOwner = booking.getItem().getOwner().getId().equals(userId);
        boolean isBooker = booking.getBooker().getId().equals(userId);

        if (!isOwner && !isBooker) {
            throw new ForbiddenException("Forbidden for defined user");
        }
        return BookingMapper.toBookingDto(booking);
    }

    @Override
    public List<BookingDto> getUserBookings(BookingState state, Long userId) {
        User user = userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        Sort sort = Sort.by(Sort.Direction.DESC, "start");
        return switch (state) {
            case ALL ->
                    BookingMapper.toBookingDtoList(bookingRep.findAllByBookerId(userId, sort));
            case CURRENT ->
                    BookingMapper.toBookingDtoList(bookingRep.findCurrentByBookerId(userId, LocalDateTime.now()));
            case PAST ->
                    BookingMapper.toBookingDtoList(bookingRep.findPastByBookerId(userId, LocalDateTime.now()));
            case FUTURE ->
                    BookingMapper.toBookingDtoList(bookingRep.findFutureByBookerId(userId, LocalDateTime.now()));
            case WAITING ->
                    BookingMapper.toBookingDtoList(bookingRep.findAllByBookerIdAndStatus(userId, WAITING, sort));
            case REJECTED ->
                    BookingMapper.toBookingDtoList(bookingRep.findAllByBookerIdAndStatus(userId, REJECTED, sort));
        };
    }

    @Override
    public List<BookingDto> getOwnerBookings(BookingState state, Long userId) {
        User user = userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
            Sort sort = Sort.by(Sort.Direction.DESC, "start");
            return switch (state) {
                case ALL -> BookingMapper.toBookingDtoList(bookingRep.findAllByItem_Owner_Id(userId, sort));
                case CURRENT ->
                        BookingMapper.toBookingDtoList(bookingRep.findCurrentByOwnerId(userId, LocalDateTime.now()));
                case PAST ->
                        BookingMapper.toBookingDtoList(bookingRep.findPastByOwnerId(userId, LocalDateTime.now()));
                case FUTURE ->
                        BookingMapper.toBookingDtoList(bookingRep.findFutureByOwnerId(userId, LocalDateTime.now()));
                case WAITING ->
                        BookingMapper.toBookingDtoList(bookingRep.findAllByItem_Owner_IdAndStatus(userId, WAITING, sort));
                case REJECTED ->
                        BookingMapper.toBookingDtoList(bookingRep.findAllByItem_Owner_IdAndStatus(userId, REJECTED, sort));
            };
        }
}
