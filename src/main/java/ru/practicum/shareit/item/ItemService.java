package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemUpdateDto;

import java.util.List;

public interface ItemService {
    ItemDto addNewItem(long userId, ItemDto itemDto);

    List<ItemDto> getAllUserItems(long userId);

    ItemDto getItemById(long itemId);

    List<ItemDto> search(String text);

    ItemDto editItem(long userId, long itemId, ItemUpdateDto itemUpdateDto);

    void deleteItem(long userId, long itemId);

    CommentDto addNewComment(Long userId, Long itemId, CommentDto commentDto);

    CommentDto getCommentById(Long itemId, Long commentId);

    List<CommentDto> getAllCommentsByUserId(Long userId);
    }
