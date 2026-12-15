package ru.practicum.shareit.user;

import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.dto.UserUpdateDto;

import java.util.List;

public interface UserService {

    UserDto getUserById(long id);

    List<UserDto> findAll();

    UserDto createUser(UserDto userDto);

    UserDto updateUser(long userId, UserUpdateDto userUpdateDto);

    void deleteUser(long id);
}
