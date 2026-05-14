package com.java.example.StayMate.repository;

import com.java.example.StayMate.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
}
