package ru.practicum.shareit.request.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import ru.practicum.shareit.user.model.User;
import java.util.Date;

@AllArgsConstructor
@Data
public class RequestDto {
    long id;
    String description;
    User requestor;
    Date created;
}
