package com.java.example.StayMate.controller;

import com.java.example.StayMate.dto.BookingDto;
import com.java.example.StayMate.dto.ProfileUpdateRequestDto;
import com.java.example.StayMate.dto.UserDto;
import com.java.example.StayMate.service.BookingService;
import com.java.example.StayMate.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final BookingService bookingService;

    @PatchMapping("/profile")
    public ResponseEntity<Void> updateProfile(@RequestBody ProfileUpdateRequestDto dto){
        userService.updateProfile(dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/myBookings")
    public ResponseEntity<List<BookingDto>> getMyBookings(){
        return ResponseEntity.ok(bookingService.getMyBookings());
    }

    @GetMapping("/myprofile")
    public ResponseEntity<UserDto> getProfile(){
        return ResponseEntity.ok(userService.getProfile());
    }




}
