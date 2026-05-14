package com.java.example.StayMate.controller;

import com.java.example.StayMate.dto.HotelDto;
import com.java.example.StayMate.dto.HotelInfoDto;
import com.java.example.StayMate.dto.HotelPriceDto;
import com.java.example.StayMate.dto.HotelSearchRequest;
import com.java.example.StayMate.entity.Hotel;
import com.java.example.StayMate.repository.HotelRepository;
import com.java.example.StayMate.service.HotelService;
import com.java.example.StayMate.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
public class HotelBrowseController {

    private final InventoryService inventoryService;
    private final HotelService hotelService;
    private final HotelRepository hotelRepository;

    @GetMapping("/serach")
    public ResponseEntity<Page<HotelPriceDto>>searchHotel(@RequestBody HotelSearchRequest hotelSearchRequest){
        Page<HotelPriceDto> page = inventoryService.searchHotel(hotelSearchRequest);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{hotelId}/info")
    public ResponseEntity<HotelInfoDto> getHotelInfo(@PathVariable Long hotelId){


        return ResponseEntity.ok(hotelService.getHotelInfoById(hotelId));
    }

    @GetMapping("/test/{id}")
    public Hotel test(@PathVariable Long id) {
        return hotelRepository.findById(id).orElse(null);
    }

    @GetMapping("/all-hotels")
    public List<Hotel> getAllHotels() {
        return hotelRepository.findAll();
    }



}
