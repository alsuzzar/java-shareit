package ru.practicum.shareit.booking.model;

import jakarta.persistence.*;
import lombok.*;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "bookings")
public class Booking {

   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   long id;

   @Column(name = "start_date", nullable = false)
   LocalDateTime start;

   @Column(name = "end_date", nullable = false)
   LocalDateTime end;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "item_id", nullable = false)
   Item item;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "booker_id", nullable = false)
   User booker;

   @Enumerated(EnumType.STRING)
   @Column(nullable = false)
   BookingStatus status;

   public Booking(long id, LocalDateTime start, LocalDateTime end, Item item, User booker) {
      this.id = id;
      this.start = start;
      this.end = end;
      this.item = item;
      this.booker = booker;
   }
}
