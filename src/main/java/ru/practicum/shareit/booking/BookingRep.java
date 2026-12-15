package ru.practicum.shareit.booking;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingState;
import ru.practicum.shareit.booking.model.BookingStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRep extends JpaRepository<Booking, Long> {

    List<Booking> findAllByBookerIdAndStatus(Long userId, BookingStatus status, Sort sort);

    List<Booking> findAllByBookerId(Long userId, Sort sort);

    List<Booking> findAllByBookerId(Long userId);

    @Query("""
    SELECT b FROM Booking b
    WHERE b.booker.id = :userId
      AND b.start <= :now
      AND b.end >= :now
      ORDER BY b.start DESC
    """)
    List<Booking> findCurrentByBookerId(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    @Query("""
    SELECT b FROM Booking b
    WHERE b.booker.id = :userId
    AND b.end < :now
    ORDER BY b.start DESC
    """)
    List<Booking> findPastByBookerId(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    @Query("""
    SELECT b FROM Booking b
    WHERE b.booker.id = :userId
    AND b.start > :now
    ORDER BY b.start DESC
    """)
    List<Booking> findFutureByBookerId(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    List<Booking> findAllByItem_Owner_IdAndStatus(
            Long userId, BookingStatus status, Sort sort);

    List<Booking> findAllByItem_Owner_Id(Long userId, Sort sort);

    @Query("""
    SELECT b FROM Booking b
    WHERE b.item.owner.id = :userId
      AND b.start <= :now
      AND b.end >= :now
      ORDER BY b.start DESC
    """)
    List<Booking> findCurrentByOwnerId(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    @Query("""
    SELECT b FROM Booking b
    WHERE b.item.owner.id = :userId
    AND b.end < :now
    ORDER BY b.start DESC
    """)
    List<Booking> findPastByOwnerId(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    @Query("""
    SELECT b FROM Booking b
    WHERE b.item.owner.id = :userId
    AND b.start > :now
    ORDER BY b.start DESC
    """)
    List<Booking> findFutureByOwnerId(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    Optional<Booking> findFirstByItem_IdAndStatusAndEndBeforeOrderByStartDesc(
            Long itemId, BookingStatus approved, LocalDateTime now);

    Optional<Booking> findFirstByItem_IdAndStatusAndStartAfterOrderByStartAsc(
            Long itemId, BookingStatus status, LocalDateTime now);

    boolean existsByItem_IdAndBooker_IdAndStatusAndEndBefore(
            Long itemId, Long bookerId, BookingStatus status, LocalDateTime now);

    boolean existsByItem_IdAndStatusAndEndGreaterThanEqual(Long itemId, BookingStatus status, LocalDateTime now);

    boolean existsByBooker_IdAndStatusAndEndGreaterThanEqual(
            Long bookerId, BookingStatus status, LocalDateTime now);

    boolean existsByItem_Owner_IdAndStatusAndEndGreaterThanEqual(
            Long ownerId, BookingStatus status, LocalDateTime now);

    List<Booking> findAllByItem_Id(Long itemId);
}
