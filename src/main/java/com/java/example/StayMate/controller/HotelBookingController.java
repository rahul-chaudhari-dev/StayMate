package com.java.example.StayMate.controller;

import com.java.example.StayMate.dto.BookingDto;
import com.java.example.StayMate.dto.BookingRequest;
import com.java.example.StayMate.dto.GuestDto;
import com.java.example.StayMate.dto.PaymentVerificationRequestDto;
import com.java.example.StayMate.service.BookingService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/booking")
public class HotelBookingController {

    private final BookingService bookingService;

    @PostMapping("/init")
    public ResponseEntity<BookingDto> intializeBooking(@RequestBody BookingRequest bookingRequest){
        return ResponseEntity.ok(bookingService.intializeBooking(bookingRequest));
    }

    @PostMapping("/{bookingId}/addGuests")
    public ResponseEntity<BookingDto> addGuests(@PathVariable Long bookingId, @RequestBody List<GuestDto> guestDtoList){
        return ResponseEntity.ok(bookingService.addGuests(bookingId,guestDtoList));
    }

    @PostMapping("/{bookingId}/payment")
    public ResponseEntity<?> createPayment(
            @PathVariable Long bookingId){

        return ResponseEntity.ok(
                bookingService.createPayment(bookingId)
        );
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(
            @RequestBody PaymentVerificationRequestDto request){

        bookingService.verifyPayment(request);

        return ResponseEntity.ok(
                "Payment Verified Successfully"
        );
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable Long bookingId){

        return ResponseEntity.ok(
                bookingService.cancelBooking(bookingId)
        );
    }






}
