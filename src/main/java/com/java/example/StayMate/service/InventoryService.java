package com.java.example.StayMate.service;

import com.java.example.StayMate.dto.*;
import com.java.example.StayMate.entity.Room;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface InventoryService {

    void intializeRoomForaYear(Room room);

    void deleteAllInventories(Room room);


    Page<HotelPriceDto> searchHotel(HotelSearchRequest hotelSearchRequest);

    List<InventoryDto> getAllInventoryOfRoom(Long roomId);

    void updateInventory(Long roomId, UpdateInventoryRequestDto updateInventoryRequestDto);
}
