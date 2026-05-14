package com.java.example.StayMate.service;

import com.java.example.StayMate.dto.BookingDto;
import com.java.example.StayMate.dto.BookingRequest;
import com.java.example.StayMate.dto.GuestDto;
import com.java.example.StayMate.dto.PaymentVerificationRequestDto;

import java.util.Map;

import java.util.List;

public interface BookingService {


    BookingDto intializeBooking(BookingRequest bookingRequest);

    BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList);

    Map<String, Object> createPayment(Long bookingId);

    void verifyPayment(PaymentVerificationRequestDto request);

    Void cancelBooking(Long bookingId);
}
