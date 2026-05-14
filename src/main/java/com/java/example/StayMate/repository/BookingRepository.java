package com.java.example.StayMate.repository;

import com.java.example.StayMate.dto.BookingDto;
import com.java.example.StayMate.entity.Booking;
import com.java.example.StayMate.entity.Hotel;
import com.java.example.StayMate.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByHotel(Hotel hotel);

    List<Booking> findByHotelAndCreatedAtBetween(Hotel hotel, LocalDateTime startDateTime, LocalDateTime endDateTime);

    List<Booking> findByUser(User user);
}
