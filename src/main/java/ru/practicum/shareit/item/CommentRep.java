package ru.practicum.shareit.item;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.shareit.item.model.Comment;

import java.util.List;

public interface CommentRep extends JpaRepository<Comment, Long> {

    List<Comment> findAllByAuthor_Id(Long authorId);

    List<Comment> findAllByItem_Id(Long itemId);
}
