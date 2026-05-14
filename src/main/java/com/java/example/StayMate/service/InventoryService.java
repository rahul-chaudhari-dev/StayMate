package com.java.example.StayMate.service;

import com.java.example.StayMate.dto.HotelDto;
import com.java.example.StayMate.dto.HotelPriceDto;
import com.java.example.StayMate.dto.HotelSearchRequest;
import com.java.example.StayMate.entity.Room;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service

public interface InventoryService {

    void intializeRoomForaYear(Room room);

    void deleteAllInventories(Room room);


    Page<HotelPriceDto> searchHotel(HotelSearchRequest hotelSearchRequest);
}
