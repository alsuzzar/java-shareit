package ru.practicum.shareit.user.dto;

import ru.practicum.shareit.user.model.User;

import java.util.ArrayList;
import java.util.List;

public class UserMapper {
        public static UserDto toUserDto(User user) {
            UserDto userDto = new UserDto(user.getName(), user.getEmail());
            userDto.setId(user.getId());
            return userDto;
        }

    public static User toUser(UserDto userDto) {
        return new User(
                userDto.getName(),
                userDto.getEmail()
        );
    }

    public static List<UserDto> mapToUserDtoList(Iterable<User> users) {
        List<UserDto> dtos = new ArrayList<>();
        for (User user : users) {
            dtos.add(toUserDto(user));
        }
        return dtos;
    }
}
