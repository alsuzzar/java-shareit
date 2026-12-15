package ru.practicum.shareit.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserDto {

    private long id;

    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    public UserDto(String name, String email) {
        this.name = name;
        this.email = email;
    }
}