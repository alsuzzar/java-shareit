package ru.practicum.shareit.user;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.BookingRep;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.errorHandler.BadRequestException;
import ru.practicum.shareit.errorHandler.NotFoundException;
import ru.practicum.shareit.errorHandler.ValidationException;
import ru.practicum.shareit.item.CommentRep;
import ru.practicum.shareit.item.ItemRep;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.dto.UserMapper;
import ru.practicum.shareit.user.dto.UserUpdateDto;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;

import static ru.practicum.shareit.booking.model.BookingStatus.APPROVED;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    private final UserRep repository;
    private final ItemRep itemRep;
    private final BookingRep bookingRep;
    private final CommentRep commentRep;

    @Override
    public UserDto getUserById(long id) {
    User user = repository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        return UserMapper.toUserDto(user);
    }

    @Override
    public List<UserDto> findAll() {
        List<User> userList = repository.findAll();
        return UserMapper.mapToUserDtoList(userList);
    }

    @Override
    public UserDto createUser(UserDto userDto) {
        if (repository.existsByEmailIgnoreCase(userDto.getEmail())) {
            throw new ValidationException("Email already in use");
        }
        User user = UserMapper.toUser(userDto);
        User savedUser = repository.save(user);
        return UserMapper.toUserDto(savedUser);
    }

    @Override
    public UserDto updateUser(long userId, UserUpdateDto userUpdateDto) {
        User user = repository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (userUpdateDto.getEmail() != null) {
            if (userUpdateDto.getEmail().isBlank()) {
                throw new BadRequestException("Email can not be empty");
            }

            if (!userUpdateDto.getEmail().equalsIgnoreCase(user.getEmail())) {
                if (repository.existsByEmailIgnoreCaseAndIdNot(userUpdateDto.getEmail(), userId)) {
                    throw new ValidationException("Email already in use");
                }
                user.setEmail(userUpdateDto.getEmail());
            }
        }
        if (userUpdateDto.getName() != null) {
            if (userUpdateDto.getName().isBlank()) {
                throw new BadRequestException("Name can not be empty");
            }
            user.setName(userUpdateDto.getName());
        }
        return UserMapper.toUserDto(repository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(long userId) {
        LocalDateTime now = LocalDateTime.now();
        repository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (bookingRep.existsByBooker_IdAndStatusAndEndGreaterThanEqual(userId, APPROVED, now)) {
            throw new ValidationException("Deletion is not possible due to active bookings of the Booker");
        }
        if (bookingRep.existsByItem_Owner_IdAndStatusAndEndGreaterThanEqual(userId, APPROVED, now)) {
            throw new ValidationException("Deletion is not possible due to active bookings of the Owner");
        }

        for (Comment comment : commentRep.findAllByAuthor_Id(userId)) {
            commentRep.delete(comment);
        }

        for (Item item : itemRep.findAllByOwnerId(userId)) {
            for (Comment comment : commentRep.findAllByItem_Id(item.getId())) {
                commentRep.delete(comment);
            }
            for (Booking booking : bookingRep.findAllByItem_Id(item.getId())) {
                bookingRep.delete(booking);
            }
            itemRep.delete(item);
        }
        for (Booking booking : bookingRep.findAllByBookerId(userId)) {
            bookingRep.delete(booking);
        }
            repository.deleteById(userId);
    }
}
