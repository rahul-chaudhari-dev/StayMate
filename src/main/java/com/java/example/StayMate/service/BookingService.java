package com.java.example.StayMate.service;

import com.java.example.StayMate.dto.*;

import java.nio.file.AccessDeniedException;
import java.time.LocalDate;
import java.util.Map;

import java.util.List;

public interface BookingService {


    BookingDto intializeBooking(BookingRequest bookingRequest);

    BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList);

    Map<String, Object> createPayment(Long bookingId);

    void verifyPayment(PaymentVerificationRequestDto request);

    Void cancelBooking(Long bookingId);

    List<BookingDto> getAllBookingsByHotelId(Long hotelId);

    HotelReportDto getHotelReportById(Long hotelId, LocalDate startDate, LocalDate endDate);

    List<BookingDto> getMyBookings();

}
