package com.java.example.StayMate.service;

import com.java.example.StayMate.dto.HotelDto;
import com.java.example.StayMate.dto.HotelInfoDto;
import com.java.example.StayMate.entity.Hotel;

import java.util.List;

public interface HotelService {

    HotelDto createNewHotel(HotelDto hotelDto);

    HotelDto getHotelById(Long id);

    HotelDto updateHotelById(Long id, HotelDto hotelDto);

    void deleteHotelById(Long id);

    void activateHotel(Long id);

    HotelInfoDto getHotelInfoById(Long hotelId);

    List<HotelDto> getAllHotels();
}
