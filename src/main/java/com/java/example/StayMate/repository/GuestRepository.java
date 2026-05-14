package com.java.example.StayMate.repository;

import com.java.example.StayMate.entity.Guests;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GuestRepository extends JpaRepository<Guests, Long> {
}
