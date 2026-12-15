package ru.practicum.shareit.item;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.errorHandler.BadRequestException;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.BookingRep;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingMapper;
import ru.practicum.shareit.errorHandler.ForbiddenException;
import ru.practicum.shareit.errorHandler.NotFoundException;
import ru.practicum.shareit.errorHandler.ValidationException;
import ru.practicum.shareit.item.dto.*;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.UserRep;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static ru.practicum.shareit.booking.model.BookingStatus.APPROVED;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRep itemRep;
    private final UserRep userRep;
    private final BookingRep bookingRep;
    private final CommentRep commentRep;

    @Override
    public ItemDto addNewItem(long userId, ItemDto itemDto) {
                User user = userRep.findById(userId)
                        .orElseThrow(() -> new NotFoundException("User not found"));
                Item item = ItemMapper.toItem(itemDto);
                item.setOwner(user);
                Item savedItem = itemRep.save(item);
                return ItemMapper.toItemDto(savedItem);
            }

    @Override
    public List<ItemDto> getAllUserItems(long userId) {
        userRep.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        List<Item> items = itemRep.findAllByOwnerId(userId);
        List<ItemDto> itemDtos = ItemMapper.mapToItemDtoList(items);
        LocalDateTime now = LocalDateTime.now();
        for (ItemDto itemDto : itemDtos) {
            BookingDto lastBooking = bookingRep
                    .findFirstByItem_IdAndStatusAndEndBeforeOrderByStartDesc(
                            itemDto.getId(), APPROVED, now)
                    .map(BookingMapper::toBookingDto)
                    .orElse(null);

            BookingDto nextBooking = bookingRep
                    .findFirstByItem_IdAndStatusAndStartAfterOrderByStartAsc(
                            itemDto.getId(), APPROVED, now)
                    .map(BookingMapper::toBookingDto)
                    .orElse(null);

            List<CommentDto> comments = commentRep.findAllByItem_Id(itemDto.getId()).stream()
                    .map(CommentMapper::toCommentDto)
                    .toList();

            itemDto.setLastBooking(lastBooking);
            itemDto.setNextBooking(nextBooking);
            itemDto.setComments(comments);
        }
        return itemDtos;
        }

    @Override
    public ItemDto getItemById(long itemId) {
        Item item = itemRep.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item not found"));
        ItemDto itemDto = ItemMapper.toItemDto(item);
        List<CommentDto> comments = commentRep.findAllByItem_Id(itemId).stream()
                .map(CommentMapper::toCommentDto)
                .toList();

        itemDto.setComments(comments);
        return itemDto;
    }

    @Override
    public List<ItemDto> search(String text) {
        if (text == null || text.isBlank()) {
            return new ArrayList<>();
        }
        List<Item> items = itemRep.search(text);
        return ItemMapper.mapToItemDtoList(items);
    }

    @Override
    public ItemDto editItem(long userId, long itemId, ItemUpdateDto itemUpdateDto) {
        Item item = itemRep.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item not found"));
        User user = userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (!item.getOwner().getId().equals(user.getId())) {
            throw new ForbiddenException("User is not the owner");
        }

        if (itemUpdateDto.getName() != null) {
            if (itemUpdateDto.getName().isBlank()) {
                throw new BadRequestException("Name can not be empty");
            }
            item.setName(itemUpdateDto.getName());
        }

        if (itemUpdateDto.getDescription() != null) {
            if (itemUpdateDto.getDescription().isBlank()) {
                throw new BadRequestException("Description can not be empty");
            }
            item.setDescription(itemUpdateDto.getDescription());
        }

        if (itemUpdateDto.getAvailable() != null) {
            item.setAvailable(itemUpdateDto.getAvailable());
        }

        Item savedItem = itemRep.save(item);
        return ItemMapper.toItemDto(savedItem);
    }

    @Override
    @Transactional
    public void deleteItem(long userId, long itemId) {
        Item item = itemRep.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item not found"));
        User user = userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (!item.getOwner().getId().equals(user.getId())) {
            throw new ForbiddenException("User is not the owner");
        }

        if (bookingRep.existsByItem_IdAndStatusAndEndGreaterThanEqual(itemId, APPROVED, LocalDateTime.now())) {
            throw new ValidationException("Deletion is not possible due to active bookings");
        }

        for (Comment comment : commentRep.findAllByItem_Id(itemId)) {
            commentRep.delete(comment);
        }
        for (Booking booking : bookingRep.findAllByItem_Id(itemId)) {
            bookingRep.delete(booking);
        }
        itemRep.delete(item);
    }

    @Override
    public CommentDto addNewComment(Long userId, Long itemId, CommentDto commentDto) {
        LocalDateTime now = LocalDateTime.now();
            User user = userRep.findById(userId)
                    .orElseThrow(() -> new NotFoundException("User not found"));
            Item item = itemRep.findById(itemId)
                    .orElseThrow(() -> new NotFoundException("Item not found"));
        if (!bookingRep.existsByItem_IdAndBooker_IdAndStatusAndEndBefore(itemId, userId, APPROVED, now)) {
            throw new BadRequestException("Comment can only be left after the approved booking is completed");
        }

        Comment comment = CommentMapper.toComment(commentDto);
        comment.setAuthor(user);
        comment.setItem(item);
        comment.setCreated(now);
        Comment savedComment = commentRep.save(comment);
            return CommentMapper.toCommentDto(savedComment);
        }

    @Override
    public CommentDto getCommentById(Long itemId, Long commentId) {
        Item item = itemRep.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item not found"));

        Comment comment = commentRep.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Comment not found"));
        if (!comment.getItem().getId().equals(item.getId())) {
            throw new NotFoundException("Comment for this item not found");
        }
        return CommentMapper.toCommentDto(comment);
    }

    @Override
    public List<CommentDto> getAllCommentsByUserId(Long userId) {
        userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        List<Comment> comments = commentRep.findAllByAuthor_Id(userId);
        return CommentMapper.mapToCommentDtoList(comments);
    }
}

